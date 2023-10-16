package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.ObjectRoleDto;
import com.sunsheen.mom.generate.pojo.dto.object.role.RoleCreateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ObjectService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class ObjectServiceImpl implements ObjectService {


    private final GlobalProperties globalProperties;

    public ObjectServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful getRoleAll(String projectName, String fullPath) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        List<ObjectRoleDto> objectRoleDtoList = new ArrayList<>();
        String parent = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        File[] files = FileUtil.ls(parent);
        for (File file : files) {
            if (file.isFile()) {
                String fileName = file.getName();
                if (fileName.startsWith("DX.R")) {
                    String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                    ObjectRoleDto objectRoleDto = JSON.parseObject(content, ObjectRoleDto.class);
                    objectRoleDtoList.add(objectRoleDto);
                }
            }
        }
        return Restful.builder().msg("获取全部角色信息成功").data(objectRoleDtoList).build();
    }


    @Override
    public Restful createRole(RoleCreateDto roleCreateDto) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), roleCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fileName = roleCreateDto.getObjectRole().getName() + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_ROLE_INFO;
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER,
                roleCreateDto.getFullPath(), fileName).toFile();
        long dateTime = DateUtil.current();
        roleCreateDto.getObjectRole().setId(StrUtil.uuid().replace("-", ""));
        roleCreateDto.getObjectRole().setUpdateTime(dateTime);
        roleCreateDto.getObjectRole().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(roleCreateDto.getObjectRole()), file, CharsetUtil.CHARSET_UTF_8);
        String projectRelativePath = Paths.get(roleCreateDto.getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, roleCreateDto.getFullPath()).toString();
        ProjectNodeUtil.updateDotProject(project.getAbsolutePath(), projectRelativePath, fileName, roleCreateDto.getObjectRole().getAsName());
        return Restful.builder().msg("新建角色成功").build();
    }


    @Override
    public Restful updateRole(RoleCreateDto roleCreateDto) {
        return null;
    }

}
