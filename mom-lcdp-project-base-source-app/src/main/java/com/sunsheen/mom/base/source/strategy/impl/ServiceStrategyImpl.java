/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.FuncServMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@RequiredArgsConstructor
@Service(BaseSourceConstants.SERVICE)
public class ServiceStrategyImpl implements ComponentStrategy<FuncServ> {
    private static final String BUCKET = BucketLibType.SERVICE_BUCKET.toString();

    private final FuncServMapper funcServMapper;
    private final CompMapper compMapper;
    private final TmpMapper tmpMapper;
    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        ServiceMetadata serviceMetadata = objectMapper.readValue(conflict.getResContent(), ServiceMetadata.class);
        FuncServ service = ConvertUtil.convertServiceMetadataToService(serviceMetadata);
        String code = service.getCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> service.getVersion() + "";
            case HANDLE_TYPE_CREATE -> {
                String version = funcServMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield service.getVersion() + "";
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
    public FuncServ storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        ServiceMetadata serviceMetadata = objectMapper.readValue(conflict.getResContent(), ServiceMetadata.class);
        FuncServ service = ConvertUtil.convertServiceMetadataToService(serviceMetadata);
        String code = service.getCode();
        String version = codeIdMapping.get(code);
        service.setVersion(Double.parseDouble(version));
        service.setId(service.getCode() + "_" + version);
        storageService.uploadFile(BUCKET, service.getStorePath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        // TODO 索引写入
        return service;
    }

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<FuncServ> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputServiceLib(conflict, resType, minioStorPath, datas, versionMap);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath) throws Exception {

        return analysisServiceConflict(relativePath, info, filePath);
    }

    private void inputServiceLib(Conflict conflict, String resType, String minioStorPath, List<FuncServ> datas, Map<String, String> versionMap) throws Exception {
        try {
            ServiceMetadata serviceMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
                    ServiceMetadata.class, true, CopyOptions.create());
            FuncServ service = ConvertUtil.convertServiceMetadataToService(serviceMetadata);
            String code = service.getCode();
            String originVersion = service.getVersion() + "";
            switch (conflict.getHandleType()) {
                case HANDLE_TYPE_COVER: {
                    versionMap.put(code, originVersion);
                    // 修改数据库信息
                    funcServMapper.updateFuncServMaxVersion(service);
                    // 删除原来的对象
                    storageService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                    break;
                }
                case HANDLE_TYPE_CREATE: {
                    String version = funcServMapper.getMaxVersionByCode(code);
                    if (CharSequenceUtil.isEmpty(version)) {
                        versionMap.put(code, originVersion);
                    } else {
                        double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                        versionMap.put(code, actualVersion + "");
                    }

                    datas.add(service);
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
                    new ByteArrayInputStream(JSONUtil.toJsonStr(service).getBytes()));
            // 上传iml文件内容
            // 上传src文件内容（源文件）
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            throw new TransactionalException("服务入库异常：" + e.getMessage());
        }
    }


    private List<Conflict> analysisServiceConflict(String relativePath, String info, String filePath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        ServiceMetadata serviceMetadata = JSONUtil.toBean(info, ServiceMetadata.class);
        conflict.setResIml(JSONUtil.toJsonStr(serviceMetadata.getReference()));
        conflict.setResContent(info);
        FuncServ funcServ =
                ConvertUtil.convertServiceMetadataToService(serviceMetadata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = funcServ.getStorePath();
        conflict.setResFilepath(minioStorPath);
        // 判断存储的对象是否存在
        if (storageService.isObjectExist(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath)) {
            // 获取场景单元的内容比对
            InputStream is = storageService.getObject(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath);
            String content = IoUtil.read(is, Charset.forName("UTF-8"));
            boolean isEq = true;
            // 如果获取的文件内容不为空
            if (StringUtils.isNotEmpty(content)) {
                FuncServ servTarget = BeanUtil.mapToBean(
                        (StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
                        FuncServ.class, true, CopyOptions.create());
                isEq = funcServ.equals(servTarget);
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
        conflict.setConfVersion(funcServ.getVersion() + "");
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.SERVICE.toString());
        conflict.setResId(funcServ.getId());
        conflicts.add(conflict);
        return conflicts;
    }


}
