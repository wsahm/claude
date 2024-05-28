/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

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
@Service(BaseSourceConstants.DOMAIN)
public class DomainStrategyImpl implements ComponentStrategy<Domain> {
    private static final String BUCKET = BucketLibType.DOMAIN_BUCKET.toString();

    private final DomainMapper domainMapper;
    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    private final TmpMapper tmpMapper;

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<Domain> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputDomainLib(conflict, resType, minioStorPath, datas, versionMap);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {
        return new ArrayList<>();
        // return analysisDomainConflict(relativePath, info, filePath);
    }

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        BaseMetadata<?, ?, ?> domainMetadata = objectMapper.readValue(conflict.getResContent(), BaseMetadata.class);
        Domain domain = ConvertUtil.convertDomainMetadataToDomain(domainMetadata);
        String code = domain.getDomnCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> domain.getVersion();
            case HANDLE_TYPE_CREATE -> {
                String version = domainMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield domain.getVersion();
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
    public Domain storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        BaseMetadata<?, ?, ?> domainMetadata = objectMapper.readValue(conflict.getResContent(), BaseMetadata.class);
        Domain domain = ConvertUtil.convertDomainMetadataToDomain(domainMetadata);
        String code = domain.getDomnCode();
        String version = codeIdMapping.get(code);
        domain.setVersion(version);
        domain.setDomnId(domain.getDomnCode() + "_" + version);
        storageService.uploadFile(BUCKET, domain.getDomnStorPath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        // TODO 索引写入
        return domain;
    }

    private void inputDomainLib(Conflict conflict, String resType, String minioStorPath, List<Domain> domains,
                                Map<String, String> versionMap) throws Exception {
        Map domainJson = JSON.parseObject(conflict.getResContent());
        BaseMetadata domainMetadata = BeanUtil.mapToBean(domainJson, BaseMetadata.class, true, CopyOptions.create());
        Domain domain = ConvertUtil.convertDomainMetadataToDomain(domainMetadata);
        String code = domain.getDomnCode();
        String originVersion = domain.getVersion();
        try {
            // 覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                versionMap.put(code, originVersion);
                // 修改数据库信息
                domainMapper.updateSceneMaxVersion(domain);
                // 删除原来的对象
                storageService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                // 创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                String version = domainMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    versionMap.put(code, originVersion);
                } else {
                    double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                    versionMap.put(code, actualVersion + "");
                }
                domains.add(domain);
            }
            // 上传info文件内容
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(domain).getBytes()));
            // 上传iml文件内容
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(new RelEntity()).getBytes()));
            // 上传src文件内容（源文件）
            storageService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            throw new TransactionalException("业务域入库发生异常：" + e.getMessage(), e);
        }

    }

    private List<Conflict> analysisDomainConflict(String relativePath, String info, String filePath) throws Exception {

        List<Conflict> retConflicts = new ArrayList<>();
        if (StringUtils.isNotEmpty(info)) {
            Map<String, Object> domainJson = JSONUtil.toBean(info, Map.class);
            // Map domainJson = JSON.parseObject(info);
            // 遍历domain.domn.info文件中的key
            for (Map.Entry<String, Object> entry : domainJson.entrySet()) {
                Object value = entry.getValue();
                // 获取BaseMetaData对象
                BaseMetadata domainMetadata = BeanUtil.mapToBean(JSON.parseObject(value.toString()), BaseMetadata.class,
                        true, CopyOptions.create());
                // 得到对象的描写信息和引用信息
                String tempInfo = domainMetadata.getMeta() != null ? domainMetadata.getMeta().toString() : "";
                String tempIml = domainMetadata.getReference() != null
                        ? JSONUtil.toJsonStr(domainMetadata.getReference())
                        : "";

                Conflict conflict = new Conflict();
                conflict.setResFilepath(relativePath);
                conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
                conflict.setOrgFilepath(filePath);
                conflict.setResContent(JSONUtil.toJsonStr(domainMetadata));
                conflict.setResIml(tempIml);
                Domain domain = ConvertUtil.convertDomainMetadataToDomain(domainMetadata);
                // 冲突ID
                conflict.setId(UUID.randomUUID().toString());
                String minioStorPath = domain.getDomnStorPath();
                conflict.setResFilepath(minioStorPath);
                // 如果域已经存在
                if (storageService.isObjectExist(BucketLibType.DOMAIN_BUCKET.toString(), domain.getDomnCode())) {
                    // 获取域的内容比对
                    InputStream is = storageService.getObject(BucketLibType.DOMAIN_BUCKET.toString(), minioStorPath);
                    String content = IoUtil.read(is, Charset.forName("UTF-8"));
                    boolean isEq = true;
                    // 如果获取的文件内容不为空
                    if (StringUtils.isNotEmpty(content)) {
                        Domain domainTarget = BeanUtil.mapToBean(
                                (StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
                                Domain.class, true, CopyOptions.create());
                        isEq = domain.equals(domainTarget);
                    } else {
                        isEq = false;
                    }
                    conflict.setConfType(
                            !isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
                    conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString()
                            : ConflictType.NORMAL_TEXT.toString());
                } else {
                    conflict.setConfType(ConflictType.NOT_FOUND.toString());
                    conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
                }
                conflict.setResType(ResLibType.DOAMIN.toString());
                conflict.setConfVersion(domain.getVersion());
                conflict.setCreatedBy("system");
                conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                conflict.setCreationIp(Ipv4Util.LOCAL_IP);
                conflict.setResId(domain.getDomnId());
                retConflicts.add(conflict);
            }
        }
        return retConflicts;
    }

}
