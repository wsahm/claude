package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.SceneMetadata;
import com.sunsheen.mom.generate.pojo.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.dto.scene.SceneCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.SceneSaveDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.service.TaskService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SceneServiceImpl implements SceneService {

    private final TaskService taskService;

    private final GlobalProperties globalProperties;


    private final String rootPath;

    public SceneServiceImpl(GlobalProperties globalProperties, TaskService taskService) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }


    @Override
    public Restful getAll(String projectName) {
        String biz = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER).toString();
        List<BaseMetadata.Meta> result = Arrays.stream(FileUtil.ls(biz))
                .filter(file -> file.getName().startsWith("CJ"))
                .map(file -> {
                    String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                    SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
                    return sceneMetadata.getMeta();
                }).collect(Collectors.toList());
        return Restful.builder().data(result).build();
    }

    @Override
    public Restful create(SceneCreateDto sceneCreateDto) {
        String projectName = sceneCreateDto.getProjectName();
        String name = sceneCreateDto.getName();
        //创建场景文件夹和文件
        File sceneInfo = createScene(Paths.get(rootPath, projectName).toString(), name);
        //将场景信息文件写入到.scen.info文件内


        return Restful.builder().msg("场景新建成功").build();
    }

    @Override
    public Restful save(SceneSaveDto sceneSaveDto) {
        String projectName = sceneSaveDto.getProjectName();


        //通知任务面板
        taskService.addTask(projectName, sceneSaveDto.getScene());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code).toFile();
        //删文件
        FileUtil.del(file);
        //todo 删除.oml文件

        return Restful.builder().msg("场景删除成功").build();
    }

    @Override
    public Restful get(String projectName, String code) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, code, code + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        SceneMetadata sceneMetadata = JSON.parseObject(content, SceneMetadata.class);


        return Restful.builder().msg("读取场景内容成功").build();
    }


    /**
     * 创建场景目录和文件
     *
     * @return 场景.scen.info文件
     */
    private File createScene(String projectPath, String sceneName) {
        File file = Paths.get(projectPath, ProjectConstants.BIZ_PARENT_FOLDER, sceneName, sceneName + ProjectConstants.SUFFIX_SCEN_INFO).toFile();
        //创建场景文件夹
        FileUtil.mkParentDirs(file);
        //创建场景文件
        try {
            file.createNewFile();
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
