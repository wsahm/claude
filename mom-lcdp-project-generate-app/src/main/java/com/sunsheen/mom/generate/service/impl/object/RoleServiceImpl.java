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
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.RoleService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    private final GlobalProperties globalProperties;

    public RoleServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful getAll(String projectName, String fullPath) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        List<RoleDto> roleDtoList = new ArrayList<>();
        String parent = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        File[] files = FileUtil.ls(parent);
        for (File file : files) {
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
        String fullPath = roleCreateDto.getFullPath();
        File project = Paths.get(globalProperties.getProject().getRootPath(), roleCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fileName = roleCreateDto.getRole().getName() + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_ROLE_INFO;
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath, fileName).toFile();
        long dateTime = DateUtil.current();
        if (StrUtil.isEmpty(roleCreateDto.getRole().getId())) {
            roleCreateDto.getRole().setId(StrUtil.uuid().replace("-", ""));
        }
        roleCreateDto.getRole().setFullPath(Paths.get(fullPath, fileName).toString());
        roleCreateDto.getRole().setUpdateTime(dateTime);
        roleCreateDto.getRole().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(roleCreateDto.getRole()), file, CharsetUtil.CHARSET_UTF_8);
        String projectRelativePath = Paths.get(roleCreateDto.getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        ProjectNodeUtil.updateDotProject(project.getAbsolutePath(), projectRelativePath, fileName, roleCreateDto.getRole().getAsName());
        return Restful.builder().msg("新建角色成功").build();
    }


    @Override
    public Restful update(RoleCreateDto roleCreateDto) {
        String fullPath = roleCreateDto.getFullPath();
        String projectName = roleCreateDto.getProjectName();
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        RoleDto roleDto = JSON.parseObject(content, RoleDto.class);
        roleDto.setName(roleCreateDto.getRole().getName());
        String fileName = Paths.get(fullPath).getFileName().toString();
        String newName = roleDto.getName() + fileName.substring(fileName.indexOf("_"));
        roleDto.setFullPath(Paths.get(Paths.get(fullPath).getParent().toString(), newName).toString());
        roleDto.setAsName(roleCreateDto.getRole().getAsName());
        roleDto.setDescribe(roleCreateDto.getRole().getDescribe());
        roleDto.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(roleDto), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(newName);
        fileNode.setAsName(roleDto.getAsName());
        String targetFullPath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        Path iml = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeUtil.modifyFile(targetFullPath, fileNode, iml);
        return Restful.builder().msg("修改角色成功").build();
    }
}
