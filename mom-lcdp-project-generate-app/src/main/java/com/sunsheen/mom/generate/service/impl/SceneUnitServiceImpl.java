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
        String asName = sceneUnitCreateDto.getAsName();
        String parentId = sceneUnitCreateDto.getParentId();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(path);
        ProjectNodeDto p1 = ProjectNodeUtil.findNodeById(projectNodeDto, parentId);
        //新建场景单元
        String projectAbsolutelyPath = Paths.get(rootPath, p1.getFullPath()).toString();
        String fileContent = ResourceUtil.readUtf8Str(ProjectManagerConstants.SCENE_UNIT_JONS_PATH);
        String infoName = name + ProjectManagerConstants.SUFFIX_UNIT_INFO;
        fileContent = fileContent.replace("${scene_unit.cfg}", name + ProjectManagerConstants.SUFFIX_UNIT_CFG)
                .replace("${scene_unit.info}", infoName)
                .replace("${scene_unit.iml}", name + ProjectManagerConstants.SUFFIX_UNIT_IML)
                .replace("${as_name.cfg}", asName + ProjectManagerConstants.SUFFIX_UNIT_CFG.substring(ProjectManagerConstants.SUFFIX_UNIT_CFG.lastIndexOf(".")))
                .replace("${as_name.info}", asName + ProjectManagerConstants.SUFFIX_UNIT_INFO.substring(ProjectManagerConstants.SUFFIX_UNIT_INFO.lastIndexOf(".")))
                .replace("${as_name.iml}", asName + ProjectManagerConstants.SUFFIX_UNIT_IML.substring(ProjectManagerConstants.SUFFIX_UNIT_IML.lastIndexOf(".")));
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

        //将新建场景单元的数据信息写入到info文件下
        File infoFile = Paths.get(projectAbsolutelyPath, name, infoName).toFile();
        InfoFileMetadata infoFileMetadata = new InfoFileMetadata();
        InfoFileMetadata.Describe describe = new InfoFileMetadata.Describe();
        describe.setId(id);
        describe.setName(name);
        describe.setAsName(asName);
        describe.setVersion("1.0");
        describe.setDesc(sceneUnitCreateDto.getDescribe());
        describe.setCreateUserId(sceneUnitCreateDto.getCreateUserId());
        long dateTime = DateUtil.current();
        describe.setCreateTime(dateTime);
        describe.setUpdateTime(dateTime);
        infoFileMetadata.setDescribe(describe);
        FileUtil.writeString(JSON.toJSONString(infoFileMetadata), infoFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().data(JSON.parseObject(result, ProjectNodeDto.class)).msg("场景单元新建成功").build();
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
    public Restful save(SceneUnitSaveDto sceneUnitSaveDto) {
        String projectName = sceneUnitSaveDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneUnitSaveDto.getSceneUnitId(), ProjectManagerConstants.SUFFIX_UNIT_INFO);
        File file = Paths.get(rootPath, fullPath).toFile();
        FileUtil.writeString(JSON.toJSONString(sceneUnitSaveDto.getSceneUnit()), file, CharsetUtil.CHARSET_UTF_8);
        taskService.addTask(projectName, sceneUnitSaveDto.getSceneUnit());
        return Restful.builder().msg("场景保存成功").build();
    }

    @Override
    public Restful get(String projectName, String sceneUnitId) {
        String projectPath = Paths.get(rootPath, projectName).toString();
        Path path = Paths.get(projectPath, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectUtil.findSceneInfoFileFullPathBySceneId(path, sceneUnitId, ProjectManagerConstants.SUFFIX_UNIT_INFO);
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
