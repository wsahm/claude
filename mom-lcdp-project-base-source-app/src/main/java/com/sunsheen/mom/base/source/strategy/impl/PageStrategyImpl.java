/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.PageMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.common.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;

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
@Service(BaseSourceConstants.PAGE)
public class PageStrategyImpl implements ComponentStrategy<Page> {
    private static final String BUCKET = BucketLibType.PAGE_BUCKET.toString();
    private final PageMapper pageMapper;
    private final TmpMapper tmpMapper;
    private final StorageStrategy storageStrategy;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        PageMetadata metadata = objectMapper.readValue(conflict.getResContent(), PageMetadata.class);
        Page page = ConvertUtil.convertPageMetadataToPage(metadata);
        String code = page.getPageCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> page.getVersion();
            case HANDLE_TYPE_CREATE -> {
                String version = pageMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield page.getVersion();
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
    public Page storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        PageMetadata metadata = objectMapper.readValue(conflict.getResContent(), PageMetadata.class);
        Page page = ConvertUtil.convertPageMetadataToPage(metadata);
        String code = page.getPageCode();
        String version = codeIdMapping.get(code);
        page.setVersion(version);
        page.setPageId(page.getPageCode() + "_" + version);

        // 审计信息更新
        String userId = UserContext.currentUser().orElse(UNKNOWN_USER).getUserid();
        String ip = UserContext.currentIP().getHostAddress();
        Instant now = Instant.now();
        page.setCreatedBy(userId);
        page.setCreatedAt(now);
        page.setCreationIp(ip);
        page.setLastEditBy(userId);
        page.setLastEditIp(ip);
        page.setUpdatedAt(now);
        storageStrategy.uploadFile(BUCKET, page.getPageStorePath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        pageMapper.save(page);
        return page;
    }

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<Page> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputPageLib(conflict, resType, minioStorPath, datas, versionMap, relsEntities);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {
        return analysisPageConflict(relativePath, info, filePath);
    }

    private List<Conflict> analysisPageConflict(String relativePath, String info, String filePath) throws Exception {
        List<Conflict> conflicts = new ArrayList<>();
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        PageMetadata pageMetadata = JSONUtil.toBean(info, PageMetadata.class);

        conflict.setResIml(JSONUtil.toJsonStr(pageMetadata.getReference()));
        conflict.setResContent(info);
        conflict.setId(UUID.randomUUID().toString());
        Page page = ConvertUtil.convertPageMetadataToPage(pageMetadata);
        String minioStorPath = page.getPageStorePath();
        conflict.setResFilepath(minioStorPath);
        // 判断存储的对象是否存在
        if (storageStrategy.isObjectExist(BucketLibType.PAGE_BUCKET.toString(), minioStorPath)) {
            // 获取场景单元的内容比对
            InputStream is = storageStrategy.getObject(BucketLibType.PAGE_BUCKET.toString(), minioStorPath);
            String content = IoUtil.read(is, StandardCharsets.UTF_8);
            boolean isEq = true;
            // 如果获取的文件内容不为空
            if (StringUtils.isNotEmpty(content)) {
                Page pageTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), Page.class, true,
                        CopyOptions.create());
                isEq = page.equals(pageTarget);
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
        conflict.setConfVersion(page.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.PAGE.toString());
        conflict.setResId(page.getPageId());
        conflicts.add(conflict);
        return conflicts;
    }

    private void inputPageLib(Conflict conflict, String resType, String minioStorPath, List<Page> pages,
                              Map<String, String> versionMap, List<RelEntity>... relsEntities) throws Exception {
        try {
            List<RelEntity> rels = relsEntities[0];
            List<RelEntity> unitAndPageRels = relsEntities[1];
            PageMetadata pageMetadata = BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
                    PageMetadata.class, true, CopyOptions.create());
            Page page = ConvertUtil.convertPageMetadataToPage(pageMetadata);
            String code = page.getPageCode();
            String originVersion = page.getVersion();
            switch (conflict.getHandleType()) {
                case HANDLE_TYPE_COVER: {
                    versionMap.put(code, originVersion);
                    // 修改数据库信息
                    pageMapper.updatePageMaxVersion(page);
                    // 删除原来的对象
                    storageStrategy.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                    break;
                }
                case HANDLE_TYPE_CREATE: {
                    String version = pageMapper.getMaxVersionByCode(code);
                    if (CharSequenceUtil.isEmpty(version)) {
                        versionMap.put(code, originVersion);
                    } else {
                        double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                        versionMap.put(code, actualVersion + "");
                    }

                    pages.add(page);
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

            /************* 页面中组装关联关系 ***************/
            RelEntity rel = null;
//			List<PageCompMetadata> compMetadataList = page.getCompPages() != null ? page.getCompPages()
//					: new ArrayList<>();
//			for (PageCompMetadata compMetadata : compMetadataList) {
//				rel = new RelEntity();
//				CompPage compPage = ConvertUtil.convertPageCompMetadataToPageComp(compMetadata);
//				// 如果是页面和组件的关系
//				if ((StringUtils.isNotEmpty(compMetadata.getReference().getBelong())
//						&& compMetadata.getReference().getBelong().startsWith(page.getPageCode()))
//						|| StringUtils.isEmpty(compMetadata.getReference().getBelong())) {
//					rel.setPreId(page.getPageId());
//					rel.setAfterId(compPage.getPageId());
//					rel.setRelStorePath(page.getPageStorePath());
//					rels.add(rel);
//				}
//			}
            // 去重
            rels = new ArrayList<>(new LinkedList<>(rels));
            /************* 页面和场景单元的关联关系 ***************/
            if (CharSequenceUtil.isNotEmpty(pageMetadata.getReference().getBelong())) {
                rel = ConvertUtil.convertDataToRelEntity(pageMetadata.getReference().getBelong(), page.getPageId(),
                        ResLibType.PAGE.toString(), page.getPageStorePath());
                unitAndPageRels.add(rel);
            }
            // 上传info文件内容
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(page).getBytes()));
            // 上传iml文件内容
//			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
//					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
//					new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            // 上传src文件内容（源文件）
            storageStrategy.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            throw new TransactionalException("页面入库发生异常：" + e.getMessage(), e);
        }
    }

}
