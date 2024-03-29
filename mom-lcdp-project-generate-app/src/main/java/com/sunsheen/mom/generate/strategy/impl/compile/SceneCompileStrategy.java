package com.sunsheen.mom.generate.strategy.impl.compile;


import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.generate.api.BaseSourceApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.CompileStrategy;
import com.sunsheen.mom.generate.utils.FileUtil;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * 场景编译成oml的解析类
 */
@Service(ProjectConstants.SUFFIX_SCEN_INFO)
public class SceneCompileStrategy implements CompileStrategy<SceneMetadata> {

    private final GlobalProperties globalProperties;

    private final BaseSourceApi baseSourceApi;

    private final String rootPath;

    public SceneCompileStrategy(GlobalProperties globalProperties, BaseSourceApi baseSourceApi) {
        this.globalProperties = globalProperties;
        this.baseSourceApi = baseSourceApi;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public OmlMetadata.Reference compile(String path) {
        SceneMetadata sceneMetadata = getMetadata(path, SceneMetadata.class);
        OmlMetadata.Reference reference = new OmlMetadata.Reference();
        reference.setCode(sceneMetadata.getMeta().getCode());
        reference.setName(sceneMetadata.getMeta().getName());
        String belong = sceneMetadata.getReference().getBelong();
        if (StrUtil.isEmpty(belong)) {
            belong = sceneMetadata.getReference().getMainBizDomain();
        }
        reference.setBelong(belong);
        reference.setPre(sceneMetadata.getReference().getPreScene());
        return reference;
    }

    @Override
    public List<BaseSourceDownload> downBaseSource(List<BaseSourceDownload> baseSourceDownloads) {
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            String type = baseSourceDownload.getSourceType();
            String version = baseSourceDownload.getSourceVersion();
            String code = baseSourceDownload.getSourceCode();
            File destinationFile = Paths.get(globalProperties.getBaseSource().getLocalPath(), code, version, code + ".hpk").toFile();
            if (!destinationFile.exists()) {
                // 资源不存在再去下载
                String id = baseSourceDownload.getId();
                Resource resource = baseSourceApi.downloadFile(type, id);
                if (resource != null && resource.exists()) {
                    try (InputStream inputStream = resource.getInputStream()) {
                        FileUtil.writeFromStream(inputStream, destinationFile);
                        baseSourceDownload.setDownSuccess(true);
                    } catch (IOException e) {
                        baseSourceDownload.setDownSuccess(false);
                    }
                } else {
                    baseSourceDownload.setDownSuccess(false);
                }
            }
        }
        return baseSourceDownloads;
    }

    @Override
    public void loadScene(List<BaseSourceDownload> baseSourceDownloads, String projectName) {
        String outDir = Paths.get(rootPath, projectName, ProjectConstants.TMP_DIR).toString();
        for (BaseSourceDownload baseSourceDownload : baseSourceDownloads) {
            if (ProjectConstants.SCENE.equals(baseSourceDownload.getSourceType())) {
                String code = baseSourceDownload.getSourceCode();
                Path path = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO);
                if (path.toFile().exists()) {
                    continue;
                }
                // 解压场景hpk
                String hpkFilePath = Paths.get(globalProperties.getBaseSource().getLocalPath(), code, baseSourceDownload.getSourceVersion(), code + ProjectConstants.SUFFIX_HPK).toString();
                ZipUtil.unzip(hpkFilePath, Paths.get(outDir, code).toString());
                moveObjectContent(outDir, code, projectName);
                moveSceneContent(outDir, code, projectName);
                //处理域信息
                loadDomainInfo(outDir, code, projectName);
                // 清空目录
                FileUtil.clean(outDir);
            }
        }
    }

    /**
     * 移动场景文件
     */
    private void moveSceneContent(String tmpPath, String sceneName, String projectName) {
        String scenePath = Paths.get(tmpPath, sceneName).toString();
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ);
        File[] files = FileUtil.ls(scenePath);
        for (File file : files) {
            if (file.isDirectory() && file.getName().startsWith(ProjectConstants.SCENE_CODE_PREFIX_CJ)) {
                // 移动场景目录
                FileUtil.move(file.toPath(), target, false);
            }
        }
    }

    /**
     * 移动对象文件
     */
    private void moveObjectContent(String tmpPath, String sceneName, String projectName) {
        Path src = Paths.get(tmpPath, sceneName, ProjectConstants.OBJECT_DIR);
        if (!FileUtil.exist(src.toFile())) {
            return;
        }
        Path target = Paths.get(rootPath, projectName, ProjectConstants.BASE_PARENT_FOLDER, ProjectConstants.BIZ, ProjectConstants.OBJECT_DIR);
        // 移动对象目录
        FileUtil.moveContent(src, target, true);
    }

    /**
     * 处理域信息
     */
    private void loadDomainInfo(String tmpPath, String sceneName, String projectName) {
        Path tmpDomain = Paths.get(tmpPath, sceneName, ProjectConstants.DOMAIN_FILENAME);
        Path bizDomain = Paths.get(rootPath, projectName, ProjectConstants.DOMAIN_BIZ_PARENT_FOLDER_PATH);
        Map<String, DomainMetadata> tmpMap = FileUtil.readJsonToMap(tmpDomain, DomainMetadata.class);
        Map<String, DomainMetadata> bizMap = FileUtil.readJsonToMap(bizDomain, DomainMetadata.class);
        bizMap.putAll(tmpMap);
        FileUtil.writeString(bizMap, bizDomain);
    }
}
