package com.sunsheen.mom.generate.service.impl.object;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.DasRegistryApi;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.DasServiceProviderDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceCreateDto;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.InServiceService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class InServiceServiceImpl implements InServiceService {


    private final DasRegistryApi dasRegistryApi;

    private final GlobalProperties globalProperties;

    public InServiceServiceImpl(GlobalProperties globalProperties, DasRegistryApi dasRegistryApi) {
        this.globalProperties = globalProperties;
        this.dasRegistryApi = dasRegistryApi;
    }

    @Override
    public Restful getAll(String projectName, String fullPath) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        List<InServiceDto> inServiceDtos = new ArrayList<>();
        String parent = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        File[] files = FileUtil.ls(parent);
        for (File file : files) {
            if (file.isFile()) {
                String fileName = file.getName();
                if (fileName.startsWith("DX.I")) {
                    String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                    InServiceDto inServiceDto = JSON.parseObject(content, InServiceDto.class);
                    inServiceDtos.add(inServiceDto);
                }
            }
        }
        return Restful.builder().msg("获取全部内部接口信息成功").data(inServiceDtos).build();
    }

    @Override
    public Restful create(InServiceCreateDto inServiceCreateDto) {
        String fullPath = inServiceCreateDto.getFullPath();
        File project = Paths.get(globalProperties.getProject().getRootPath(), inServiceCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fileName = inServiceCreateDto.getInService().getName() + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_IN_SERVICE_INFO;
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath, fileName).toFile();
        long dateTime = DateUtil.current();
        if (StrUtil.isEmpty(inServiceCreateDto.getInService().getId())) {
            inServiceCreateDto.getInService().setId(StrUtil.uuid().replace("-", ""));
        }
        for (InServiceDto.Attribute attribute : inServiceCreateDto.getInService().getAttributes()) {
            if (StrUtil.isEmpty(attribute.getId())) {
                attribute.setId(StrUtil.uuid().replace("-", ""));
            }
        }
        inServiceCreateDto.getInService().setFullPath(Paths.get(fullPath, fileName).toString());
        inServiceCreateDto.getInService().setId(StrUtil.uuid().replace("-", ""));
        inServiceCreateDto.getInService().setUpdateTime(dateTime);
        inServiceCreateDto.getInService().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(inServiceCreateDto.getInService()), file, CharsetUtil.CHARSET_UTF_8);
        String projectRelativePath = Paths.get(inServiceCreateDto.getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        ProjectNodeUtil.updateDotProject(project.getAbsolutePath(), projectRelativePath, fileName, inServiceCreateDto.getInService().getAsName());
        return Restful.builder().msg("新建内部接口成功").build();
    }

    @Override
    public Restful update(InServiceCreateDto inServiceCreateDto) {
        String fullPath = inServiceCreateDto.getFullPath();
        String projectName = inServiceCreateDto.getProjectName();
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        InServiceDto inServiceDto = JSON.parseObject(content, InServiceDto.class);
        inServiceDto.setName(inServiceCreateDto.getInService().getName());
        String fileName = Paths.get(fullPath).getFileName().toString();
        String newName = inServiceDto.getName() + fileName.substring(fileName.indexOf("_"));
        inServiceDto.setFullPath(Paths.get(Paths.get(fullPath).getParent().toString(), newName).toString());
        inServiceDto.setAsName(inServiceCreateDto.getInService().getAsName());
        inServiceDto.setDescribe(inServiceCreateDto.getInService().getDescribe());
        inServiceDto.setBind(inServiceCreateDto.getInService().getBind());
        inServiceDto.setAttributes(inServiceCreateDto.getInService().getAttributes());
        inServiceDto.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(inServiceDto), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(newName);
        fileNode.setAsName(inServiceDto.getAsName());
        String targetFullPath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        Path iml = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeUtil.modifyFile(targetFullPath, fileNode, iml);
        return Restful.builder().msg("修改内部接口成功").build();
    }

    @Override
    public Restful getDasService(String projectName) {
        List<DasServiceProviderDto> dasServiceProviderDto = dasRegistryApi.getProviders(projectName).getBody();
        return Restful.builder().msg("获取das服务成功").data(dasServiceProviderDto).build();
    }

}
