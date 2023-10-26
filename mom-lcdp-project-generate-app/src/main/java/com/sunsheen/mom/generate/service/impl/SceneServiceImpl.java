package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.InfoFileMetadata;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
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
        Restful<ProjectNodeDto> restful = projectService.view(projectName, ProjectManagerConstants.BIZ);
        List<ProjectNodeDto> result = ProjectNodeUtil.searchByPrefix(restful.getData(), "CJ");
        return Restful.builder().data(result).build();
    }

    @Override
    public Restful create(SceneCreateDto sceneCreateDto) {
        String projectName = sceneCreateDto.getProjectName();
        String name = sceneCreateDto.getName();
        String asName = sceneCreateDto.getAsName();
        String parentId = sceneCreateDto.getParentId();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(path);
        ProjectNodeDto p1 = ProjectNodeUtil.findNodeById(projectNodeDto, parentId);
        //新建场景
        String projectAbsolutelyPath = Paths.get(rootPath, p1.getFullPath()).toString();
        String fileContent = ResourceUtil.readUtf8Str(ProjectManagerConstants.SCENE_JONS_PATH);
        String infoName = name + ProjectManagerConstants.SUFFIX_SCEN_INFO;
        fileContent = fileContent.replace("${scene.cfg}", name + ProjectManagerConstants.SUFFIX_SCEN_CFG)
                .replace("${scene.info}", infoName)
                .replace("${scene.iml}", name + ProjectManagerConstants.SUFFIX_SCEN_IML)
                .replace("${as_name.cfg}", asName + ProjectManagerConstants.SUFFIX_SCEN_CFG.substring(ProjectManagerConstants.SUFFIX_SCEN_CFG.lastIndexOf(".")))
                .replace("${as_name.info}", asName + ProjectManagerConstants.SUFFIX_SCEN_INFO.substring(ProjectManagerConstants.SUFFIX_SCEN_INFO.lastIndexOf(".")))
                .replace("${as_name.iml}", asName + ProjectManagerConstants.SUFFIX_SCEN_IML.substring(ProjectManagerConstants.SUFFIX_SCEN_IML.lastIndexOf(".")));
        ProjectNodeDto p2 = JSON.parseObject(fileContent, ProjectNodeDto.class);
        p2.setAsName(asName);
        p2.setName(name);
        ProjectNodeUtil.addId(p2);
        String id = StrUtil.uuid();
        p2.setId(id);
        String result = JSON.toJSONString(p2);
        p1.putDirectorie(p2);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path);

        ProjectNodeDto rootNode = new ProjectNodeDto(projectAbsolutelyPath);
        ProjectCreateDto projectCreateDto = new ProjectCreateDto();
        projectCreateDto.setProjectName(projectName);
        ProjectNodeUtil.createNode(rootPath, rootNode, p2, projectCreateDto, false);

        //将新建场景的数据信息写入到info文件下
        File infoFile = Paths.get(projectAbsolutelyPath, name, infoName).toFile();
        InfoFileMetadata infoFileMetadata = new InfoFileMetadata();
        InfoFileMetadata.Describe describe = new InfoFileMetadata.Describe();
        describe.setId(id);
        describe.setName(name);
        describe.setAsName(asName);
        describe.setVersion("1.0");
        describe.setDesc(sceneCreateDto.getDescribe());
        describe.setCreateUserId(sceneCreateDto.getCreateUserId());
        long dateTime = DateUtil.current();
        describe.setCreateTime(dateTime);
        describe.setUpdateTime(dateTime);
        infoFileMetadata.setDescribe(describe);
        FileUtil.writeString(JSON.toJSONString(infoFileMetadata), infoFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().data(JSON.parseObject(result, ProjectNodeDto.class)).msg("场景新建成功").build();
    }

    @Override
    public Restful save(SceneSaveDto sceneSaveDto) {
        String projectName = sceneSaveDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneSaveDto.getSceneId(), ProjectManagerConstants.SUFFIX_SCEN_INFO);
        File sceneFile = Paths.get(rootPath, fullPath).toFile();
        FileUtil.writeString(JSON.toJSONString(sceneSaveDto.getScene()), sceneFile, CharsetUtil.CHARSET_UTF_8);
        taskService.addTask(projectName, sceneSaveDto.getScene());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String id) {
        Path path = Paths.get(rootPath, projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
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
        Path path = Paths.get(projectPath, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneId, ProjectManagerConstants.SUFFIX_SCEN_INFO);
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
