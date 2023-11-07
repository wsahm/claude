package com.sunsheen.mom.generate.service.impl.project.object;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.object.role.RoleDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.role.RoleSaveDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.RoleService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;

@Service
public class RoleServiceImpl implements RoleService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public RoleServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful getAll(String projectName, String code) {
        return Restful.builder().msg("获取全部角色信息成功").build();
    }


    @Override
    public Restful create(RoleSaveDto roleSaveDto) {
        String projectName = roleSaveDto.getProjectName();
        RoleDto roleDto = roleSaveDto.getRole();
        String code = roleDto.getCode();
        String fileName = code + ProjectConstants.SUFFIX_ROLE_INFO;
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("角色对象已存在[根据物质编码检测],无法新增").build();
        }
        long dateTime = DateUtil.current();
        //组装meta
        RoleMetadata.Meta meta = BeanUtil.copyProperties(roleDto, RoleMetadata.Meta.class);
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        RoleMetadata roleMetadata = new RoleMetadata();
        roleMetadata.setModelVersion("1.0");
        roleMetadata.setMeta(meta);
        roleMetadata.setReference(new BaseMetadata.Reference());
        roleMetadata.setSource(new BaseMetadata.Source());
        FileUtil.writeString(JSON.toJSONString(roleMetadata), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("新建角色成功").build();
    }


    @Override
    public Restful update(RoleSaveDto roleSaveDto) {
        String projectName = roleSaveDto.getProjectName();
        String oldCode = roleSaveDto.getCode();
        String fileName = oldCode + ProjectConstants.SUFFIX_ROLE_INFO;
        File oldFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (!oldFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("角色对象不存在[根据物质编码检测],无法修改").build();
        }
        String text = FileUtil.readString(oldFile, CharsetUtil.CHARSET_UTF_8);
        RoleMetadata roleMetadata = JSON.parseObject(text, RoleMetadata.class);
        roleMetadata.getMeta().setName(roleSaveDto.getRole().getName());
        roleMetadata.getMeta().setDescribe(roleSaveDto.getRole().getDescribe());
        roleMetadata.getMeta().setUpdateTime(DateUtil.current());
        return Restful.builder().msg("修改角色成功").build();
    }
}
