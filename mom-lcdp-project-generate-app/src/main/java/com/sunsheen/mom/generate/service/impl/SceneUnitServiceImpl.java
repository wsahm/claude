package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.SceneUnitDto;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitSaveDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SceneUnitService;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.SceneUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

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
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        //新建场景单元

        return Restful.builder().msg("场景单元新建成功").build();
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
    public Restful save(SceneUnitSaveDto sceneUnitSaveDto) {
        String projectName = sceneUnitSaveDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneUnitSaveDto.getSceneUnitId(), ProjectConstants.SUFFIX_UNIT_INFO);
        File file = Paths.get(rootPath, fullPath).toFile();
        FileUtil.writeString(JSON.toJSONString(sceneUnitSaveDto.getSceneUnit()), file, CharsetUtil.CHARSET_UTF_8);
        taskService.addTask(projectName, sceneUnitSaveDto.getSceneUnit());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful get(String projectName, String sceneUnitId) {
        String projectPath = Paths.get(rootPath, projectName).toString();
        Path path = Paths.get(projectPath, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneUnitId, ProjectConstants.SUFFIX_UNIT_INFO);
        File file = Paths.get(rootPath, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        if (StrUtil.isEmpty(content)) {
            return Restful.builder().msg("读取场景内容").data(content).build();
        }
        SceneUnitDto sceneUnitDto = JSON.parseObject(content, SceneUnitDto.class);
        Map<String, FlowDataDto> flowData = sceneUnitDto.getFlowData();
        for (String key : flowData.keySet()) {
            FlowDataDto data = flowData.get(key);
            data.setInService(SceneUtil.readData(InServiceDto.class, data, path, rootPath));
            data.setOutService(SceneUtil.readData(OutServiceDto.class, data, path, rootPath));
            data.setRole(SceneUtil.readData(RoleDto.class, data, path, rootPath));
            data.setData(SceneUtil.readData(DataDto.class, data, path, rootPath));
        }
        return Restful.builder().msg("读取场景单元内容成功").data(sceneUnitDto).build();
    }
}
