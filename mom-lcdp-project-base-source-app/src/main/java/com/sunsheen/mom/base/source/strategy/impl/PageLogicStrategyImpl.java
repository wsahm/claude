/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.PageLogicMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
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
@Service(BaseSourceConstants.PAGE_LOGIC)
public class PageLogicStrategyImpl implements ComponentStrategy<PageLogic> {
    private static final String BUCKET = BucketLibType.PAGELOGIC_BUCKET.toString();
    private final PageLogicMapper pageLogicMapper;
    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        PageFlowMetadata metadata = objectMapper.readValue(conflict.getResContent(), PageFlowMetadata.class);
        PageLogic pagelogic = ConvertUtil.convertPageFlowMetadataToPageLogic(metadata);
        String code = pagelogic.getLogiCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> pagelogic.getVersion();
            case HANDLE_TYPE_CREATE -> {
                String version = pageLogicMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield pagelogic.getVersion();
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
    public PageLogic storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        PageFlowMetadata metadata = objectMapper.readValue(conflict.getResContent(), PageFlowMetadata.class);
        PageLogic pagelogic = ConvertUtil.convertPageFlowMetadataToPageLogic(metadata);
        String code = pagelogic.getLogiCode();
        String version = codeIdMapping.get(code);
        pagelogic.setVersion(version);
        pagelogic.setLogiId(pagelogic.getLogiCode() + "_" + version);

        // 审计信息更新
        String userId = UserContext.currentUser().orElse(UNKNOWN_USER).getUserid();
        String ip = UserContext.currentIP().getHostAddress();
        Instant now = Instant.now();
        pagelogic.setCreatedBy(userId);
        pagelogic.setCreatedAt(now);
        pagelogic.setCreationIp(ip);
        pagelogic.setLastEditBy(userId);
        pagelogic.setLastEditIp(ip);
        pagelogic.setUpdatedAt(now);

        storageService.uploadFile(BUCKET, pagelogic.getLogiStorePath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        pageLogicMapper.save(pagelogic);
        return pagelogic;
    }

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<PageLogic> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputPageLogicLib(conflict, resType, minioStorPath, datas, compImg, versionMap, relsEntities);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {
        return analysisPageLogicConflict(relativePath, info, filePath);
    }

    private void inputPageLogicLib(Conflict conflict, String resType, String minioStorPath, List<PageLogic> pagelogics,
                                   String compImg, Map<String, String> versionMap, List<RelEntity>... relsEntities) throws Exception {
        try {
            List<RelEntity> unitAndRels = relsEntities[0];
            List<RelEntity> rels = relsEntities[1];
            PageFlowMetadata logiMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
                    PageFlowMetadata.class, true, CopyOptions.create());
            PageLogic pagelogic = ConvertUtil.convertPageFlowMetadataToPageLogic(logiMetadata);
            // 预览图
            pagelogic.setLogiView(compImg);
            String code = pagelogic.getLogiCode();
            String originVersion = pagelogic.getVersion();
            // 覆盖
            switch (conflict.getHandleType()) {
                case HANDLE_TYPE_COVER: {
                    versionMap.put(code, originVersion);
                    // 修改数据库信息
                    pageLogicMapper.updatePageLogicMaxVersion(pagelogic);
                    // 删除原来的对象
                    storageService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                    break;
                }
                case HANDLE_TYPE_CREATE: {
                    String version = pageLogicMapper.getMaxVersionByCode(code);
                    if (CharSequenceUtil.isEmpty(version)) {
                        versionMap.put(code, originVersion);
                    } else {
                        double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                        versionMap.put(code, actualVersion + "");
                    }

                    pagelogics.add(pagelogic);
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
            // 增加页面逻辑流与场景单元的关联关系
            String belong = logiMetadata.getReference().getBelong();
            RelEntity rel = ConvertUtil.convertDataToRelEntity(belong, pagelogic.getLogiId(),
                    ResLibType.PAGE_LOGIC.toString(), pagelogic.getLogiStorePath());
            new RelEntity();
            unitAndRels.add(rel);

            // 上传info文件内容
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(pagelogic).getBytes()));
            // 上传iml文件内容
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            // 上传src文件内容（源文件）
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            throw new TransactionalException("页面逻辑流入库发生异常：" + e.getMessage(), e);
        }
    }

    /**
     * @return com.sunsheen.cn.mombr.entity.Conflict || created at 2023/11/6 16:21
     * @author LQ
     * @Describe 解析页面逻辑流获取冲突信息
     * @params [relativePath, info, filePath]
     */
    private List<Conflict> analysisPageLogicConflict(String relativePath, String info, String filePath)
            throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        PageFlowMetadata flowMetadata = BeanUtil.mapToBean(JSON.parseObject(info), PageFlowMetadata.class, true,
                CopyOptions.create());
        conflict.setResIml(JSONUtil.toJsonStr(flowMetadata.getReference()));
        conflict.setResContent(info);
        conflict.setId(UUID.randomUUID().toString());
        PageLogic pageLogic = ConvertUtil.convertPageFlowMetadataToPageLogic(flowMetadata);
        String minioStorPath = pageLogic.getLogiStorePath();
        conflict.setResFilepath(minioStorPath);
        // 判断存储的对象是否存在
        if (storageService.isObjectExist(BucketLibType.PAGELOGIC_BUCKET.toString(), minioStorPath)) {
            // 获取场景单元的内容比对
            InputStream is = storageService.getObject(BucketLibType.PAGELOGIC_BUCKET.toString(), minioStorPath);
            String content = IoUtil.read(is, Charset.forName("UTF-8"));
            boolean isEq = true;
            // 如果获取的文件内容不为空
            if (StringUtils.isNotEmpty(content)) {
                PageLogic pagelogicTarget = BeanUtil.mapToBean(
                        (StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
                        PageLogic.class, true, CopyOptions.create());
                isEq = pageLogic.equals(pagelogicTarget);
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
        conflict.setConfVersion(pageLogic.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.PAGE_LOGIC.toString());
        conflict.setResId(pageLogic.getLogiId());
        conflicts.add(conflict);
        return conflicts;
    }

}
