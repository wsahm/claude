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
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitSaveDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SceneUnitService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;

@Service
public class SceneUnitServiceImpl implements SceneUnitService {

    private final GlobalProperties globalProperties;

    public SceneUnitServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful create(SceneUnitCreateDto sceneUnitCreateDto) {
        String projectName = sceneUnitCreateDto.getProjectName();
        String name = sceneUnitCreateDto.getName();
        String asName = sceneUnitCreateDto.getAsName();
        String parentFullPath = sceneUnitCreateDto.getParentFullPath();
        File projectFile = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(projectFile.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(file);
        //新建场景
        String projectRelativePath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, parentFullPath).toString();
        String projectAbsolutelyPath = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, parentFullPath).toString();
        ProjectNodeDto p1 = ProjectNodeUtil.findNodeByFullPath(projectNodeDto, projectRelativePath);
        String fileContent = ResourceUtil.readUtf8Str(ProjectManagerConstants.SCENE_UNIT_JONS_PATH);
        String infoName = name + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_UNIT_INFO;
        fileContent = fileContent.replace("${scene_unit.cfg}", name + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_UNIT_CFG)
                .replace("${scene_unit.info}", infoName)
                .replace("${scene_unit.iml}", name + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_UNIT_IML)
                .replace("${scene_unit_content.unit}", name + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_UNIT)
                .replace("${as_name.unit}", asName + ProjectManagerConstants.SUFFIX_UNIT.substring(ProjectManagerConstants.SUFFIX_UNIT.lastIndexOf(".")))
                .replace("${as_name.cfg}", asName + ProjectManagerConstants.SUFFIX_UNIT_CFG.substring(ProjectManagerConstants.SUFFIX_UNIT_CFG.lastIndexOf(".")))
                .replace("${as_name.info}", asName + ProjectManagerConstants.SUFFIX_UNIT_INFO.substring(ProjectManagerConstants.SUFFIX_UNIT_INFO.lastIndexOf(".")))
                .replace("${as_name.iml}", asName + ProjectManagerConstants.SUFFIX_UNIT_IML.substring(ProjectManagerConstants.SUFFIX_UNIT_IML.lastIndexOf(".")));
        ProjectNodeDto p2 = JSON.parseObject(fileContent, ProjectNodeDto.class);
        p2.setAsName(asName);
        String sceneName = name + "_" + DateUtil.current();
        p2.setName(sceneName);
        p1.putDirectorie(p2);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), file.toPath());
        ProjectNodeDto rootNode = new ProjectNodeDto(projectAbsolutelyPath);
        ProjectCreateDto projectCreateDto = new ProjectCreateDto();
        projectCreateDto.setProjectName(projectName);
        ProjectNodeUtil.createNode(globalProperties.getProject().getRootPath(), rootNode, p2, projectCreateDto, false);
        //将新建场景的数据信息写入到info文件下
        File infoFile = Paths.get(projectAbsolutelyPath, sceneName, infoName).toFile();
        InfoFileMetadata infoFileMetadata = new InfoFileMetadata();
        InfoFileMetadata.Describe describe = new InfoFileMetadata.Describe();
        describe.setId(StrUtil.uuid().replace("-", ""));
        describe.setName(name);
        describe.setAsName(asName);
        describe.setVersion("1.0");
        describe.setDesc(sceneUnitCreateDto.getDesc());
        describe.setCreateUserId(sceneUnitCreateDto.getCreateUserId());
        long dateTime = DateUtil.current();
        describe.setCreateTime(dateTime);
        describe.setUpdateTime(dateTime);
        infoFileMetadata.setDescribe(describe);
        FileUtil.writeString(JSON.toJSONString(infoFileMetadata), infoFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("场景单元新建成功").build();
    }

    @Override
    public Restful delete(String projectName, String fullPath) {
        File delFile = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        if (!delFile.exists() || delFile.isFile()) {
            Restful.builder().code(Restful.CODE_ERROR).msg("[" + delFile.getName() + "]目录不存在").build();
        }
        FileUtil.del(delFile);
        File file = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(file);
        ProjectNodeDto d1 = new ProjectNodeDto(delFile.getName());
        String targetFullPath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, Paths.get(fullPath).getParent().toString()).toString();
        ProjectNodeUtil.deleteDirectoriesToNode(projectNodeDto, targetFullPath, d1);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), file.toPath());
        return Restful.builder().msg("场景删除成功").build();
    }

    @Override
    public Restful save(SceneUnitSaveDto sceneUnitSaveDto) {
        String projectName = sceneUnitSaveDto.getProjectName();
        File projectFile = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fullPath = sceneUnitSaveDto.getFullPath();
        File sceneUnitFile = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        FileUtil.writeString(JSON.toJSONString(sceneUnitSaveDto), sceneUnitFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("场景单元保存成功").build();
    }
}
