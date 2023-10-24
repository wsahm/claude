package com.sunsheen.mom.generate.service.impl.object;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleCreateDto;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.enums.project.ProjectNodeEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.RoleService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public RoleServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful getAll(String projectName, String sceneId) {
        File project = Paths.get(rootPath, projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        List<ProjectNodeDto.FileNode> fileNodes = ProjectUtil.findObjectFileBySceneId(path, sceneId, ProjectNodeEnums.role.name());
        List<RoleDto> roleDtoList = new ArrayList<>();
        for (ProjectNodeDto.FileNode fileNode : fileNodes) {
            File file = Paths.get(rootPath, fileNode.getFullPath()).toFile();
            if (file.isFile()) {
                String fileName = file.getName();
                if (fileName.startsWith("DX.R")) {
                    String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                    RoleDto roleDto = JSON.parseObject(content, RoleDto.class);
                    roleDtoList.add(roleDto);
                }
            }
        }
        return Restful.builder().msg("获取全部角色信息成功").data(roleDtoList).build();
    }


    @Override
    public Restful create(RoleCreateDto roleCreateDto) {
        String sceneId = roleCreateDto.getId();
        File project = Paths.get(rootPath, roleCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto role = ProjectUtil.findObjectNodeBySceneId(path, sceneId, ProjectNodeEnums.role.name());
        String fileName = roleCreateDto.getRole().getName() + ProjectManagerConstants.SUFFIX_ROLE_INFO;
        File file = Paths.get(rootPath, role.getFullPath(), fileName).toFile();
        long dateTime = DateUtil.current();

        String id = roleCreateDto.getRole().getId();
        if (StrUtil.isEmpty(roleCreateDto.getRole().getId())) {
            String id1 = StrUtil.uuid();
            roleCreateDto.getRole().setId(id1);
            id = id1;
        }
        roleCreateDto.getRole().setUpdateTime(dateTime);
        roleCreateDto.getRole().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(roleCreateDto.getRole()), file, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(roleCreateDto.getRole().getAsName());
        newFileNode.setId(id);
        newFileNode.setVersion("1.0");
        ProjectNodeUtil.addFileToNode(project.getAbsolutePath(), role.getId(), newFileNode);
        return Restful.builder().msg("新建角色成功").build();
    }


    @Override
    public Restful update(RoleCreateDto roleCreateDto) {
        String id = roleCreateDto.getId();
        String projectName = roleCreateDto.getProjectName();
        File project = Paths.get(rootPath, projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectNodeUtil.findFileFullPathById(path, id);
        File file = Paths.get(rootPath, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        RoleDto roleDto = JSON.parseObject(content, RoleDto.class);
        roleDto.setName(roleCreateDto.getRole().getName());
        String newName = roleDto.getName() + ProjectManagerConstants.SUFFIX_ROLE_INFO;
        roleDto.setAsName(roleCreateDto.getRole().getAsName());
        roleDto.setDescribe(roleCreateDto.getRole().getDescribe());
        roleDto.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(roleDto), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeUtil.modifyFileById(project.getAbsolutePath(), id, new ProjectNodeDto.FileNode(roleDto.getAsName(), newName));
        return Restful.builder().msg("修改角色成功").build();
    }
}
