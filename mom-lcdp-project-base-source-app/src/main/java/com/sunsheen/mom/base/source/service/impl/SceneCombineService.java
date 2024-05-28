package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.ObjectLibMapper;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.dao.SceneUnitMapper;
import com.sunsheen.mom.base.source.exception.BusinessException;
import com.sunsheen.mom.base.source.interceptor.UserContext;
import com.sunsheen.mom.base.source.pojo.entity.*;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.CombineService;
import com.sunsheen.mom.base.source.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import static com.sunsheen.mom.base.source.pojo.enums.FileEndEnum.INFO;
import static com.sunsheen.mom.base.source.pojo.enums.FileEndEnum.SOURCE;
import static com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum.*;

/**
 * 场景 压缩包组合服务
 *
 * @author wangning 2024/05/07
 */
@Slf4j
@Component("sceneCombineService")
@RequiredArgsConstructor
public class SceneCombineService implements CombineService {
    @Value("${mom.tmp.down-path}")
    private String tempDir;
    private final SceneMapper sceneMapper;
    private final DomainMapper domainMapper;
    private final SceneUnitMapper sceneUnitMapper;
    private final StorageService storageService;
    private final SceneUnitCombineService sceneCombineService;
    private final ObjectLibMapper objectLibMapper;

    @Override
    public File combine(String id) {
        Path rootDirectory = createCacheDirectory();
        List<Scene> scenes = sceneMapper.getAllSubScene(id);
        Set<String> domainIds = new HashSet<>();

        for (Scene scene : scenes) {
            Path sceneDirectory = createSceneDirectoryIfNotExists(rootDirectory, scene);
            writeSceneInfoFile(sceneDirectory, scene);
            List<SceneUnit> sceneUnits = sceneUnitMapper.findAllBySceneId(scene.getScenId());
            for (SceneUnit sceneUnit : sceneUnits) {
                Path unitDirectory = sceneDirectory.resolve(sceneUnit.getUnitCode());
                sceneCombineService.combineToDirectory(sceneUnit, unitDirectory);
            }
            domainIds.add(scene.getDomnId());
        }


        //TODO 处理object文件夹
        Path objectDirectory = rootDirectory.resolve("object");
        if (Files.notExists(objectDirectory) || !Files.isDirectory(objectDirectory)) {
            try {
                Files.createDirectories(objectDirectory);
            } catch (IOException e) {
                throw new BusinessException("对象文件夹创建失败", e);
            }
        }
        for (Scene scene : scenes) {
            if (scene.getObjectData() != null && !scene.getObjectData().isEmpty()) {
                for (BusiDocument document : objectLibMapper.findObjDataById(scene.getObjectData())) {
                    Path file = objectDirectory.resolve(document.getDocuCode() + OBJ_DATA + INFO);
                    FileUtil.writeFromStream(storageService.getObject(BucketLibType.DATA_BUCKET.toString(), document.getDocuStorePath()), file.toFile());
                    log.info("数据对象[{}]写入文件：{}", document.getDocuId(), file);
                }
            }

            if (scene.getObjectRoles() != null && !scene.getObjectRoles().isEmpty()) {
                for (ObjRole role : objectLibMapper.findObjRoleByIds(scene.getObjectRoles())) {
                    Path file = objectDirectory.resolve(role.getCode() + OBJ_ROLE + INFO);
                    FileUtil.writeFromStream(storageService.getObject(BucketLibType.ROLE_BUCKET.toString(), role.getStorPath()), file.toFile());
                    log.info("角色[{}]写入文件：{}", role.getId(), file);
                }
            }
        }

        // 处理业务域文件
        Path domainFile = rootDirectory.resolve("domain" + DOMAIN + INFO);
        String domainContent = getDomainContent(domainIds);
        log.info("业务域写入文件：{}", domainFile);
        FileUtil.writeString(domainContent, domainFile.toFile(), StandardCharsets.UTF_8);

        return ZipUtil.zip(rootDirectory.toFile());
    }


    private Path createCacheDirectory() {
        Path cacheDirectory = Paths.get(tempDir, "场景下载压缩包" + System.currentTimeMillis());
        try {
            Files.createDirectories(cacheDirectory);
            return cacheDirectory;
        } catch (IOException e) {
            log.error("临时文件夹创建失败:", e);
            throw new IllegalStateException("临时文件夹创建失败:", e);
        }

    }

    private Path createSceneDirectoryIfNotExists(Path rootDirectory, Scene scene) {
        Path path = rootDirectory.resolve(scene.getScenCode());
        if (Files.exists(path) && Files.isDirectory(path)) {
            log.info("场景文件夹已存在：{}", path);
            return path;
        }
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            log.error("场景文件夹创建失败:", e);
            throw new IllegalStateException("场景文件夹创建失败:", e);
        }
        return path;
    }

    private void writeSceneInfoFile(Path sceneDirectory, Scene scene) {
        if (!Files.isDirectory(sceneDirectory)) {
            throw new IllegalArgumentException("路径不是文件夹：" + sceneDirectory);
        }
        Path sceneFile = sceneDirectory.resolve(scene.getScenCode() + SCENE + INFO);
        try {
            storageService.getObject(BucketLibType.SCENE_BUCKET.toString(),
                    scene.getScenStorPath().replace(INFO.toString(), SOURCE.toString()));
            InputStream in = storageService.getObject(BucketLibType.SCENE_BUCKET.toString(),
                    scene.getScenStorPath().replace(INFO.toString(), SOURCE.toString()));
            log.info("场景[{}]写入文件：{}", scene.getScenId(), sceneFile);
            FileUtil.writeFromStream(in, sceneFile.toFile());
        } catch (Exception e) {
            log.error("场景[{}]文件组合失败:{}", scene.getScenCode(), sceneFile);
            throw new BusinessException("场景[%s]文件组合失败".formatted(scene.getScenCode()), e);
        }
    }

    /**
     * 生成业务域文件内容
     *
     * @param domainIds 业务域Id列表
     * @return 文件内容
     */
    private String getDomainContent(Collection<String> domainIds) {
        List<Domain> domains = domainMapper.findAllByIdIn(domainIds);
        Map<String, JSONObject> domainContent = new LinkedHashMap<>();
        for (Domain domain : domains) {
            try (InputStream in = storageService.getObject(BucketLibType.DOMAIN_BUCKET.toString(),
                    domain.getDomnStorPath().replace(INFO.toString(), SOURCE.toString()))) {
                domainContent.put(domain.getDomnCode(), JSON.parseObject(in));
            } catch (Exception e) {
                log.error("业务域[{}]处理过程出现错误！", domain.getDomnCode(), e);
            }
        }
        return JSON.toJSONString(domainContent);
    }
}
