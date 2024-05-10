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
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.CombineService;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import io.micrometer.common.util.StringUtils;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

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

    @NonNull
    private SceneMapper sceneMapper;
    @NonNull
    private DomainMapper domainMapper;
    @NonNull
    private StorageService memoryService;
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

    @Override
    public Scene storageWith(Conflict conflict) {
        SceneMetadata sceneMetaData = JSONUtil.toBean(conflict.getResContent(), SceneMetadata.class);
        Scene scene = new Scene(sceneMetaData);

        if (HANDLE_TYPE_NORMAL.equals(conflict.getHandleType())) {
            return scene;
        } else if (HANDLE_TYPE_COVER.equals(conflict.getHandleType()) ||
                HANDLE_TYPE_CREATE.equals(conflict.getHandleType())) {
            memoryService.removeFile(BUCKET, scene.getScenStorPath());
        }
        List<RelEntity> rels = new ArrayList<>();
        if (StringUtils.isNotEmpty(scene.getPreScenId())) {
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
        if (StringUtils.isNotEmpty(scene.getParScenId())) {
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
        memoryService.uploadFile(BUCKET, scene.getScenStorPath(),
                new ByteArrayInputStream(JSONUtil.toJsonStr(scene).getBytes()));
        // 上传iml文件内容
        memoryService.uploadFile(BUCKET,
                scene.getScenStorPath().replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
        // 上传src文件内容（源文件）
        memoryService.uploadFile(BUCKET,
                scene.getScenStorPath().replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
                new ByteArrayInputStream(conflict.getResContent().getBytes()));
        return scene;
    }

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
                memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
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
            memoryService.uploadFile(BUCKET, minioStorPath,
                    new ByteArrayInputStream(JSONUtil.toJsonStr(scene).getBytes()));
            // 上传iml文件内容
            memoryService.uploadFile(BUCKET,
                    minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
                    new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
            // 上传src文件内容（源文件）
            memoryService.uploadFile(BUCKET,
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
        if (memoryService.isObjectExist(BUCKET, minioStorPath)) {
            // 获取库中已存在的场景的内容进行比对
            InputStream is = memoryService.getObject(BUCKET, minioStorPath);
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
