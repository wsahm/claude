/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.User;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.CombineService;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import io.micrometer.common.util.StringUtils;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.sunsheen.mom.base.source.interceptor.UserContext.UNKNOWN_USER;

/**
 * 场景策略实现
 *
 * @author zhengfan 2024年4月8日
 */
@Service(BaseSourceConstants.SCENE)
@RequiredArgsConstructor
public class SceneStrategyImpl implements ComponentStrategy<Scene> {
    private static final Logger logger = LoggerFactory.getLogger(SceneStrategyImpl.class);
    private static final String BUCKET = BucketLibType.SCENE_BUCKET.toString();
    private final ObjectMapper objectMapper;

    @NonNull
    private SceneMapper sceneMapper;
    @NonNull
    private DomainMapper domainMapper;
    @NonNull
    private StorageService storageService;
    @NonNull
    @Qualifier("sceneCombineService")
    private CombineService sceneCombineService;

    @Override
    public void inputLib(Conflict conflict, String resType, String minioStorPath, List<Scene> datas,
                         Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
        inputSceneLib(conflict, resType, minioStorPath, datas, versionMap);
    }

    @Override
    public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
            throws Exception {
        return CollUtil.toList(analysisSceneConflict(relativePath, info, filePath));
    }

    @SneakyThrows
    @Override
    public Map<String, String> getCodeVersionMapping(Conflict conflict) {
        SceneMetadata sceneMetaData = objectMapper.readValue(conflict.getResContent(), SceneMetadata.class);
        Scene scene = ConvertUtil.convertSceneMetadataToScene(sceneMetaData);
        String code = scene.getScenCode();
        String newVersion = switch (conflict.getHandleType()) {
            case HANDLE_TYPE_COVER -> scene.getVersion();
            case HANDLE_TYPE_CREATE -> {
                String version = sceneMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    yield scene.getVersion();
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

    @Override
    public Scene storageWith(Conflict conflict, Map<String, String> map) {
        SceneMetadata metadata = JSONUtil.toBean(conflict.getResContent(), SceneMetadata.class);
        Scene scene = new Scene(metadata);
        String parentId = metadata.getReference().getBelong();
        if (parentId != null && !parentId.isBlank() && map.containsKey(parentId)) {
            parentId += '_' + map.get(parentId);
        }
        String prevId = metadata.getReference().getPreScene();
        if (prevId != null && !prevId.isBlank()) {
            prevId += '_' + map.get(prevId);
        }
        String code = scene.getScenCode();
        String version = map.get(code);
        scene.setParScenId(parentId);
        scene.setPreScenId(prevId);
        scene.setVersion(version);
        scene.setScenId(scene.getScenId() + '_' + version);

        // 建立数据对象、角色、服务索引
        List<String> data = metadata.getReference().getObjectData().getData();
        List<String> role = metadata.getReference().getObjectData().getRole();
        List<ObjectDataMetadata.Service> service = metadata.getReference().getObjectData().getService();
        scene.setObjectData(data.stream().map(item -> item + '_' + map.get(item)).toList());
        scene.setObjectRoles(role.stream().map(item -> item + '_' + map.get(item)).toList());
        scene.setObjectServices(service.stream().map(item -> item.getCode() + '_' + map.get(item.getCode())).toList());

        // 审计数据更新
        String userId = UserContext.currentUser().orElse(UNKNOWN_USER).getUserid();
        String ip = UserContext.currentIP().getHostAddress();
        Instant now = Instant.now();
        scene.setCreatedBy(userId);
        scene.setCreatedAt(now);
        scene.setCreationIp(ip);
        scene.setLastEditBy(userId);
        scene.setLastEditIp(ip);
        scene.setUpdatedAt(now);

        // 文件上传，索引入库
        storageService.uploadFile(BUCKET, scene.getScenStorPath(), new ByteArrayInputStream(conflict.getResContent().getBytes()));
        sceneMapper.save(scene);

        return scene;
    }

    @Deprecated
    private void inputSceneLib(Conflict conflict, String resType, String minioStorPath, List<Scene> scenes,
                               Map<String, String> versionMap) throws Exception {
        try {
            SceneMetadata sceneMetaData = JSONUtil.toBean(conflict.getResContent(), SceneMetadata.class);
            Scene scene = ConvertUtil.convertSceneMetadataToScene(sceneMetaData);
            String code = scene.getScenCode();
            String originVersion = scene.getVersion();
            // 覆盖
            if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
                versionMap.put(code, originVersion);
                // 修改数据库信息
                sceneMapper.updateSceneMaxVersion(scene);
                // 删除原来的对象
                storageService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
                // 创建新版本
            } else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
                String version = sceneMapper.getMaxVersionByCode(code);
                if (CharSequenceUtil.isEmpty(version)) {
                    versionMap.put(code, originVersion);
                } else {
                    double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
                    versionMap.put(code, actualVersion + "");
                }
                scenes.add(scene);
            }
            List<RelEntity> rels = new ArrayList<>();
            if (scene != null && StringUtils.isNotEmpty(scene.getPreScenId())) {
                // 前后置关系
                RelEntity preRel = new RelEntity();
                preRel.setPreId(scene.getPreScenId());
                preRel.setAfterId(scene.getScenId());
                preRel.setIsUpdw("N");
                preRel.setCompType(ResLibType.SCENE.toString());
                preRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO.toString(),
                        FileEndEnum.RELATIONSHIP.toString()));
                rels.add(preRel);
            }
            if (scene != null && StringUtils.isNotEmpty(scene.getParScenId())) {
                // 父子关系
                RelEntity parentRel = new RelEntity();
                parentRel.setPreId(scene.getParScenId());
                parentRel.setAfterId(scene.getScenId());
                parentRel.setIsUpdw("Y");
                parentRel.setCompType(ResLibType.SCENE.toString());
                parentRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO.toString(),
                        FileEndEnum.RELATIONSHIP.toString()));
                rels.add(parentRel);
            }
            // 上传info文件内容
            storageService.uploadFile(BUCKET, minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(scene).getBytes()));
            // 上传iml文件内容
            storageService.uploadFile(BUCKET,
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            // 上传src文件内容（源文件）
            storageService.uploadFile(BUCKET,
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                    new ByteArrayInputStream(conflict.getResContent().getBytes()));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new TransactionalException("场景入库发生异常：" + e.getMessage());
        }
    }

    private Conflict analysisSceneConflict(String relativePath, String info, String filePath) throws Exception {
        Conflict conflict = new Conflict();
        conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
        conflict.setOrgFilepath(filePath);
        // 获取上传的临时文件中的对应内容并转化为scene对象
        SceneMetadata sceneMetaData = JSONUtil.toBean(info, SceneMetadata.class);
        conflict.setResContent(info);
        conflict.setResIml(JSONUtil.toJsonStr(sceneMetaData.getReference()));
        Scene scene = ConvertUtil.convertSceneMetadataToScene(sceneMetaData);
        // 冲突ID
        conflict.setId(UUID.randomUUID().toString());
        String minioStorPath = scene.getScenStorPath();
        conflict.setResFilepath(minioStorPath);
        // 判断场景的存储对象是否存在
        if (storageService.isObjectExist(BUCKET, minioStorPath)) {
            // 获取库中已存在的场景的内容进行比对
            InputStream is = storageService.getObject(BUCKET, minioStorPath);
            String content = IoUtil.read(is, Charset.forName("UTF-8"));
            boolean isEq = true;
            // 如果获取的文件内容不为空
            if (StringUtils.isNotEmpty(content)) {
                Scene sceneTarget = BeanUtil.mapToBean(
                        (StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), Scene.class,
                        true, CopyOptions.create());
                isEq = scene.equals(sceneTarget);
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
        conflict.setResType(ResLibType.SCENE.toString());
        conflict.setConfVersion(scene.getVersion());
        conflict.setCreatedBy("system");
        conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        conflict.setCreationIp(Ipv4Util.LOCAL_IP);
        conflict.setResId(scene.getScenId());
        return conflict;
    }

    @Override
    public File downLoad(String id, String fileName) {
        return sceneCombineService.combine(id);
    }

}
