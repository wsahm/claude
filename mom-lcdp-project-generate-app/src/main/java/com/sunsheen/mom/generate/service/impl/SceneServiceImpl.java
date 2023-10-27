package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.SceneDto;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.scene.SceneCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.SceneSaveDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.service.SceneService;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.SceneUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@Service
public class SceneServiceImpl implements SceneService {

    private final TaskService taskService;

    private final GlobalProperties globalProperties;

    private final ProjectService projectService;

    private final String rootPath;

    public SceneServiceImpl(GlobalProperties globalProperties, ProjectService projectService, TaskService taskService) {
        this.globalProperties = globalProperties;
        this.projectService = projectService;
        this.taskService = taskService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }


    @Override
    public Restful getAll(String projectName) {
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Restful<ProjectNodeDto> restful = projectService.view(projectName, ProjectConstants.BIZ);
        List<ProjectNodeDto> result = ProjectNodeUtil.searchByPrefix(restful.getData(), "CJ");
        return Restful.builder().data(result).build();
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

    @Override
    public Restful create(SceneCreateDto sceneCreateDto) {
        String projectName = sceneCreateDto.getProjectName();
        String name = sceneCreateDto.getName();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        //创建场景文件夹和文件
        File sceneInfo = createScene(projectFile.getAbsolutePath(), name);
        //将场景信息文件写入到.scen.info文件内
        

        return Restful.builder().msg("场景新建成功").build();
    }

    @Override
    public Restful save(SceneSaveDto sceneSaveDto) {
        String projectName = sceneSaveDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneSaveDto.getSceneId(), ProjectConstants.SUFFIX_SCEN_INFO);
        File sceneFile = Paths.get(rootPath, fullPath).toFile();
        FileUtil.writeString(JSON.toJSONString(sceneSaveDto.getScene()), sceneFile, CharsetUtil.CHARSET_UTF_8);
        taskService.addTask(projectName, sceneSaveDto.getScene());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String id) {
        Path path = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(path);
        ProjectNodeDto delNode = ProjectNodeUtil.findNodeById(projectNodeDto, id);
        //删文件
        FileUtil.del(Paths.get(rootPath, delNode.getFullPath()));
        //删除iml树结构
        ProjectNodeUtil.delDirById(projectNodeDto, delNode);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path);
        return Restful.builder().msg("场景删除成功").build();
    }

    @Override
    public Restful get(String projectName, String sceneId) {
        String projectPath = Paths.get(rootPath, projectName).toString();
        Path path = Paths.get(projectPath, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneId, ProjectConstants.SUFFIX_SCEN_INFO);
        File file = Paths.get(rootPath, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        if (StrUtil.isEmpty(content)) {
            return Restful.builder().msg("读取场景内容").data(content).build();
        }
        SceneDto sceneDto = JSON.parseObject(content, SceneDto.class);
        Map<String, FlowDataDto> flowData = sceneDto.getFlowData();
        for (String key : flowData.keySet()) {
            FlowDataDto data = flowData.get(key);
            data.setInService(SceneUtil.readData(InServiceDto.class, data, path, rootPath));
            data.setOutService(SceneUtil.readData(OutServiceDto.class, data, path, rootPath));
            data.setRole(SceneUtil.readData(RoleDto.class, data, path, rootPath));
            data.setData(SceneUtil.readData(DataDto.class, data, path, rootPath));
        }
        return Restful.builder().msg("读取场景内容成功").data(sceneDto).build();
    }

}
