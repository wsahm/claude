/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl.obj;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

import static com.sunsheen.mom.base.source.interceptor.UserContext.UNKNOWN_USER;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@RequiredArgsConstructor
@Service(BaseSourceConstants.DATA)
public class ObjDataStrategyImpl implements ComponentStrategy<BusiDocument> {
    private final static String BUCKET = BucketLibType.DATA_BUCKET.toString();
    private final ObjectLibMapper objectLibMapper;
    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        DataMetadata metadata = objectMapper.readValue(conflict.getResContent(), DataMetadata.class);
        BusiDocument document = ConvertUtil.ConvertDataMetadataToBusiDocument(metadata);
        String code = document.getDocuCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> document.getVersion();
            case HANDLE_TYPE_CREATE -> {
                String version = objectLibMapper.getObjDataMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield document.getVersion();
                } else {
                    double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                    yield actualVersion + "";
                }
            }
            case HANDLE_TYPE_NORMAL -> conflict.getConfVersion();
            default -> throw new IllegalStateException("Unexpected value: " + conflict.getHandleType());
        };
        return Map.of(code, newVersion);
    }

    @SneakyThrows
    @Override
    public BusiDocument storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        DataMetadata metadata = objectMapper.readValue(conflict.getResContent(), DataMetadata.class);
        BusiDocument document = ConvertUtil.ConvertDataMetadataToBusiDocument(metadata);
        String code = document.getDocuCode();
        String version = codeIdMapping.get(code);
        document.setVersion(version);
        document.setObjId(document.getDocuCode() + "_" + version);

        // 审计信息更新
        String ip = UserContext.currentIP().getHostAddress();
        String userId = UserContext.currentUser().orElse(UNKNOWN_USER).getUserid();
        Instant now = Instant.now();
        document.setCreatedBy(userId);
        document.setCreatedAt(now);
        document.setCreationIp(ip);
        document.setLastEditBy(userId);
        document.setLastEditIp(ip);
        document.setUpdatedAt(now);
        storageService.uploadFile(BUCKET, document.getDocuStorePath(),
                new ByteArrayInputStream(conflict.getResContent().getBytes()));
//        objectLibMapper
        objectLibMapper.saveObjData(document);

        return document;
    }

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<BusiDocument> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputObjDataLib(conflict, resType, minioStorPath, datas, versionMap, compImg);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {

        return CollUtil.toList(analysisObjDataConflict(relativePath, info, replace, filePath));
    }

    private void inputObjDataLib(Conflict conflict, String resType, String minioStorPath, List<BusiDocument> datas,
                                 Map<String, String> versionMap, String compImg) throws Exception {
        try {
            DataMetadata dataMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
                    DataMetadata.class, true, CopyOptions.create());
            BusiDocument busiDocument = ConvertUtil.ConvertDataMetadataToBusiDocument(dataMetadata);
            String code = busiDocument.getDocuCode();
            String originVersion = busiDocument.getVersion();
            switch (conflict.getHandleType()) {
                case HANDLE_TYPE_COVER: {
                    versionMap.put(code, originVersion);
                    // 修改数据库信息
                    objectLibMapper.updateBusiDocuMaxVersion(busiDocument);
                    // 删除原来的对象
                    storageService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                    break;
                }
                case HANDLE_TYPE_CREATE: {
                    String version = objectLibMapper.getObjDataMaxVersionByCode(code);
                    if (CharSequenceUtil.isEmpty(version)) {
                        versionMap.put(code, originVersion);
                    } else {
                        double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                        versionMap.put(code, actualVersion + "");
                    }

                    datas.add(busiDocument);
                    break;
                }
                case HANDLE_TYPE_NORMAL: {
                    String version = conflict.getConfVersion();
                    versionMap.put(code, version);
                    return;
                }
                default:
                    return;
            }

            // 上传info文件内容
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(busiDocument).getBytes()));
            // 上传iml文件内容
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(conflict.getResIml().getBytes()));
            // 上传src文件内容（源文件）
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));

        } catch (Exception e) {
            throw new TransactionalException("数据对象入库异常：" + e.getMessage());
        }
    }

    private Conflict analysisObjDataConflict(String relativePath, String info, String iml, String filePath)
            throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        conflict.setResIml(iml);
        conflict.setResContent(info);
        DataMetadata dataBasedata = JSONUtil.toBean(info, DataMetadata.class);
        BeanUtil.mapToBean(JSON.parseObject(info), DataMetadata.class, true, CopyOptions.create());
        BusiDocument busiDocument = ConvertUtil.ConvertDataMetadataToBusiDocument(dataBasedata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = busiDocument.getDocuStorePath();
        conflict.setResFilepath(minioStorPath);
        // 判断存储的对象是否存在
        if (storageService.isObjectExist(BucketLibType.DATA_BUCKET.toString(), minioStorPath)) {
            // 获取场景单元的内容比对
            InputStream is = storageService.getObject(BucketLibType.DATA_BUCKET.toString(), minioStorPath);
            String content = IoUtil.read(is, StandardCharsets.UTF_8);
            boolean isEq = true;
            // 如果获取的文件内容不为空
            if (StringUtils.isNotEmpty(content)) {
                BusiDocument busiDocumentTarget = BeanUtil.mapToBean(
                        (StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
                        BusiDocument.class, true, CopyOptions.create());
                isEq = busiDocument.equals(busiDocumentTarget);
            } else {
                isEq = false;
            }
            conflict.setConfType(
                    !isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
            conflict.setConfCause(
                    !isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
        } else {
            conflict.setConfType(ConflictType.NOT_FOUND.toString());
            conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
        }
        conflict.setConfVersion(busiDocument.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.OBEJCT_DATA.toString());
        conflict.setResId(busiDocument.getDocuCode());
        return conflict;
    }

}
