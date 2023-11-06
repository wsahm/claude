package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitSaveDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SceneUnitService;
import com.sunsheen.mom.generate.service.TaskService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;

@Service
public class SceneUnitServiceImpl implements SceneUnitService {

    private final GlobalProperties globalProperties;

    private final TaskService taskService;

    private final String rootPath;

    public SceneUnitServiceImpl(GlobalProperties globalProperties, TaskService taskService) {
        this.globalProperties = globalProperties;
        this.taskService = taskService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful create(SceneUnitCreateDto sceneUnitCreateDto) {
        String projectName = sceneUnitCreateDto.getProjectName();
        String name = sceneUnitCreateDto.getName();
        //新建场景单元

        return Restful.builder().msg("场景单元新建成功").build();
    }

    @Override
    public Restful delete(String projectName, String code) {
        //先通过oml文件找到他在哪个场景单元下

        //然后才能删除


        return Restful.builder().msg("场景删除成功").build();
    }

    @Override
    public Restful save(SceneUnitSaveDto sceneUnitSaveDto) {
        String projectName = sceneUnitSaveDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }

        //通知任务面板
        taskService.addTask(projectName, sceneUnitSaveDto.getSceneUnit());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful get(String projectName, String code) {

        return Restful.builder().msg("读取场景单元内容成功").build();
    }
}
