/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl.obj;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.ObjRole;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

import static com.sunsheen.mom.base.source.interceptor.UserContext.UNKNOWN_USER;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@RequiredArgsConstructor
@Service(BaseSourceConstants.ROLE)
public class ObjRoleStrategyImpl implements ComponentStrategy<ObjRole> {
    private final static String BUCKET = BucketLibType.ROLE_BUCKET.toString();
    private final ObjectLibMapper objectLibMapper;
    private final StorageService memoryService;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        RoleMetadata metadata = objectMapper.readValue(conflict.getResContent(), RoleMetadata.class);
        ObjRole role = ConvertUtil.convertRoleMetadataToRole(metadata);
        String code = role.getCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> role.getVersion() + "";
            case HANDLE_TYPE_CREATE -> {
                String version = objectLibMapper.getObjRoleMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield role.getVersion() + "";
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
    public ObjRole storageWith(Conflict conflict, Map<String, String> codeIdMapping) {
        RoleMetadata metadata = objectMapper.readValue(conflict.getResContent(), RoleMetadata.class);
        ObjRole role = ConvertUtil.convertRoleMetadataToRole(metadata);
        String code = role.getCode();
        String version = codeIdMapping.get(code);
        role.setVersion(Double.valueOf(version));
        role.setId(role.getCode() + "_" + version);
        // 审计信息更新
        String ip = UserContext.currentIP().getHostAddress();
        String userId = UserContext.currentUser().orElse(UNKNOWN_USER).getUserid();
        Instant now = Instant.now();
        role.setCreatedBy(userId);
        role.setCreatedAt(now);
        role.setCreationIp(ip);
        role.setLastEditBy(userId);
        role.setLastEditIp(ip);
        role.setUpdatedAt(now);
        memoryService.uploadFile(BUCKET, role.getStorPath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        objectLibMapper.saveObjRole(role);
        return role;
    }

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<ObjRole> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputObjRoleLib(conflict, resType, minioStorPath, datas, versionMap);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {

        return CollUtil.toList(analysisObjRoleConflict(relativePath, info, filePath));
    }

    private void inputObjRoleLib(Conflict conflict, String resType, String minioStorPath, List<ObjRole> roles,
                                 Map<String, String> versionMap) throws Exception {
        try {
            RoleMetadata roleMetadata = JSON.parseObject(conflict.getResContent(), RoleMetadata.class);
            ObjRole role = ConvertUtil.convertRoleMetadataToRole(roleMetadata);
            String code = role.getCode();
            String originVersion = role.getVersion() + "";
            switch (conflict.getHandleType()) {
                case HANDLE_TYPE_COVER: {
                    versionMap.put(code, originVersion);
                    // 修改数据库信息
                    objectLibMapper.updateObjRoleMaxVersion(role);
                    // 删除原来的对象
                    memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                    break;
                }
                case HANDLE_TYPE_CREATE: {
                    String version = objectLibMapper.getObjRoleMaxVersionByCode(code);
                    if (CharSequenceUtil.isEmpty(version)) {
                        versionMap.put(code, originVersion);
                    } else {
                        double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                        versionMap.put(code, actualVersion + "");
                    }

                    roles.add(role);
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
            memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(role).getBytes()));
            // 上传iml文件内容
            memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(conflict.getResIml().getBytes()));
            // 上传src文件内容（源文件）
            memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            throw new TransactionalException("对象角色入库异常：" + e.getMessage());
        }
    }

    private Conflict analysisObjRoleConflict(String relativePath, String info, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        RoleMetadata roleMetadata = JSON.parseObject(info, RoleMetadata.class);
        // 采用hutool转将会报错，jsonObject不能转BaseMeta.source
        // RoleMetadata roleMetadata = JSONUtil.toBean(info, RoleMetadata.class);
        conflict.setResIml(JSONUtil.toJsonStr(roleMetadata.getReference()));
        conflict.setResContent(info);
        ObjRole role = ConvertUtil.convertRoleMetadataToRole(roleMetadata);
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = role.getStorPath();
        conflict.setResFilepath(minioStorPath);
        // 判断存储的对象是否存在
        if (memoryService.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath)) {
            // 获取场景单元的内容比对
            InputStream is = memoryService.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath);
            String content = IoUtil.read(is, CharsetUtil.CHARSET_UTF_8);
            boolean isEq = true;
            // 如果获取的文件内容不为空
            if (StringUtils.isNotEmpty(content)) {
                ObjRole roleTarget = BeanUtil.mapToBean(
                        (StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
                        ObjRole.class, true, CopyOptions.create());
                isEq = role.equals(roleTarget);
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
        conflict.setConfVersion(role.getVersion() + "");
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResType(ResLibType.OBJECT_ROLE.toString());
        conflict.setResId(role.getCode());
        return conflict;
    }

}
