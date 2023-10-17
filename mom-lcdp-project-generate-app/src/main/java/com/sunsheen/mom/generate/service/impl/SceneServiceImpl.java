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

    public SceneServiceImpl(GlobalProperties globalProperties, ProjectService projectService, TaskService taskService) {
        this.globalProperties = globalProperties;
        this.projectService = projectService;
        this.taskService = taskService;
    }


    @Override
    public Restful getAll(String projectName) {
        File projectFile = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Restful<ProjectNodeDto> restful = projectService.reactFileList(projectName, ProjectManagerConstants.BIZ);
        List<ProjectNodeDto> result = ProjectNodeUtil.searchByPrefix(restful.getData(), "CJ");
        return Restful.builder().data(result).build();
    }

    @Override
    public Restful create(SceneCreateDto sceneCreateDto) {
        String projectName = sceneCreateDto.getProjectName();
        String name = sceneCreateDto.getName();
        String asName = sceneCreateDto.getAsName();
        String parentFullPath = sceneCreateDto.getParentFullPath();
        File projectFile = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(path);
        //新建场景
        String projectRelativePath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, parentFullPath).toString();
        String projectAbsolutelyPath = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, parentFullPath).toString();
        ProjectNodeDto p1 = ProjectNodeUtil.findNodeByFullPath(projectNodeDto, projectRelativePath);
        String fileContent = ResourceUtil.readUtf8Str(ProjectManagerConstants.SCENE_JONS_PATH);
        String infoName = name + ProjectManagerConstants.SUFFIX_SCEN_INFO;
        fileContent = fileContent.replace("${scene.cfg}", name + ProjectManagerConstants.SUFFIX_SCEN_CFG)
                .replace("${scene.info}", infoName)
                .replace("${scene.iml}", name + ProjectManagerConstants.SUFFIX_SCEN_IML)
                .replace("${scene_content.scene}", name + ProjectManagerConstants.SUFFIX_SCEN)
                .replace("${as_name.scene}", asName + ProjectManagerConstants.SUFFIX_SCEN.substring(ProjectManagerConstants.SUFFIX_SCEN.lastIndexOf(".")))
                .replace("${as_name.cfg}", asName + ProjectManagerConstants.SUFFIX_SCEN_CFG.substring(ProjectManagerConstants.SUFFIX_SCEN_CFG.lastIndexOf(".")))
                .replace("${as_name.info}", asName + ProjectManagerConstants.SUFFIX_SCEN_INFO.substring(ProjectManagerConstants.SUFFIX_SCEN_INFO.lastIndexOf(".")))
                .replace("${as_name.iml}", asName + ProjectManagerConstants.SUFFIX_SCEN_IML.substring(ProjectManagerConstants.SUFFIX_SCEN_IML.lastIndexOf(".")));
        ProjectNodeDto p2 = JSON.parseObject(fileContent, ProjectNodeDto.class);
        p2.setAsName(asName);
        p2.setName(name);
        ProjectNodeUtil.addId(p2);
        p1.putDirectorie(p2);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path);
        ProjectNodeDto rootNode = new ProjectNodeDto(projectAbsolutelyPath);
        ProjectCreateDto projectCreateDto = new ProjectCreateDto();
        projectCreateDto.setProjectName(projectName);
        ProjectNodeUtil.createNode(globalProperties.getProject().getRootPath(), rootNode, p2, projectCreateDto, false);
        //将新建场景的数据信息写入到info文件下
        File infoFile = Paths.get(projectAbsolutelyPath, name, infoName).toFile();
        InfoFileMetadata infoFileMetadata = new InfoFileMetadata();
        InfoFileMetadata.Describe describe = new InfoFileMetadata.Describe();
        describe.setId(StrUtil.uuid());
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
        return Restful.builder().msg("场景新建成功").build();
    }

    @Override
    public Restful save(SceneSaveDto sceneSaveDto) {
        String projectName = sceneSaveDto.getProjectName();
        File projectFile = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fullPath = sceneSaveDto.getFullPath();
        File sceneFile = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        FileUtil.writeString(JSON.toJSONString(sceneSaveDto.getScene()), sceneFile, CharsetUtil.CHARSET_UTF_8);
        taskService.addTask(projectFile.getAbsolutePath(), sceneSaveDto.getScene());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful delete(String projectName, String fullPath) {
        File delFile = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        if (!delFile.exists() || delFile.isFile()) {
            Restful.builder().code(Restful.CODE_ERROR).msg("[" + delFile.getName() + "]目录不存在").build();
        }
        FileUtil.del(delFile);
        Path path = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(path);
        ProjectNodeDto d1 = new ProjectNodeDto(delFile.getName());
        String targetFullPath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, Paths.get(fullPath).getParent().toString()).toString();
        ProjectNodeUtil.deleteDirectoriesToNode(projectNodeDto, targetFullPath, d1);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path);
        return Restful.builder().msg("场景删除成功").build();
    }

    @Override
    public Restful get(String projectName, String fullPath) {
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
        File file = Paths.get(projectPath, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        if (StrUtil.isEmpty(content)) {
            return Restful.builder().msg("读取场景内容").data(content).build();
        }
        SceneDto sceneDto = JSON.parseObject(content, SceneDto.class);
        Map<String, FlowDataDto> flowData = sceneDto.getFlowData();
        for (String key : flowData.keySet()) {
            FlowDataDto data = flowData.get(key);
            data.setInService(SceneUtil.readData(InServiceDto.class, data, projectPath));
            data.setOutService(SceneUtil.readData(OutServiceDto.class, data, projectPath));
            data.setRole(SceneUtil.readData(RoleDto.class, data, projectPath));
            data.setData(SceneUtil.readData(DataDto.class, data, projectPath));
        }
        return Restful.builder().msg("读取场景内容成功").data(sceneDto).build();
    }

}
