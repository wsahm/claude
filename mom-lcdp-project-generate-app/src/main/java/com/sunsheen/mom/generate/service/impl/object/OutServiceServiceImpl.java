package com.sunsheen.mom.generate.service.impl.object;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceCreateDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.OutServiceService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class OutServiceServiceImpl implements OutServiceService {


    private final GlobalProperties globalProperties;

    public OutServiceServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful getAll(String projectName, String fullPath) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        List<OutServiceDto> outServiceDtos = new ArrayList<>();
        String parent = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        File[] files = FileUtil.ls(parent);
        for (File file : files) {
            if (file.isFile()) {
                String fileName = file.getName();
                if (fileName.startsWith("DX.O")) {
                    String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                    OutServiceDto outServiceDto = JSON.parseObject(content, OutServiceDto.class);
                    outServiceDtos.add(outServiceDto);
                }
            }
        }
        return Restful.builder().msg("获取全部外部接口信息成功").data(outServiceDtos).build();
    }

    @Override
    public Restful create(OutServiceCreateDto outServiceCreateDto) {
        String fullPath = outServiceCreateDto.getFullPath();
        File project = Paths.get(globalProperties.getProject().getRootPath(), outServiceCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fileName = outServiceCreateDto.getOutService().getName() + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_OUT_SERVICE_INFO;
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER,
                fullPath, fileName).toFile();
        long dateTime = DateUtil.current();
        if (StrUtil.isEmpty(outServiceCreateDto.getOutService().getId())) {
            outServiceCreateDto.getOutService().setId(StrUtil.uuid().replace("-", ""));
        }
        for (OutServiceDto.Attribute attribute : outServiceCreateDto.getOutService().getAttributes()) {
            if (StrUtil.isEmpty(attribute.getId())) {
                attribute.setId(StrUtil.uuid().replace("-", ""));
            }
        }
        outServiceCreateDto.getOutService().setFullPath(Paths.get(fullPath, fileName).toString());
        outServiceCreateDto.getOutService().setUpdateTime(dateTime);
        outServiceCreateDto.getOutService().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(outServiceCreateDto.getOutService()), file, CharsetUtil.CHARSET_UTF_8);
        String projectRelativePath = Paths.get(outServiceCreateDto.getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        ProjectNodeUtil.updateDotProject(project.getAbsolutePath(), projectRelativePath, fileName, outServiceCreateDto.getOutService().getAsName());
        return Restful.builder().msg("新建外部接口成功").build();
    }

    @Override
    public Restful update(OutServiceCreateDto outServiceCreateDto) {
        String fullPath = outServiceCreateDto.getFullPath();
        String projectName = outServiceCreateDto.getProjectName();
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        OutServiceDto outService = JSON.parseObject(content, OutServiceDto.class);
        outService.setName(outServiceCreateDto.getOutService().getName());
        String fileName = Paths.get(fullPath).getFileName().toString();
        String newName = outService.getName() + fileName.substring(fileName.indexOf("_"));
        outService.setFullPath(Paths.get(Paths.get(fullPath).getParent().toString(), newName).toString());
        outService.setAsName(outServiceCreateDto.getOutService().getAsName());
        outService.setDescribe(outServiceCreateDto.getOutService().getDescribe());
        outService.setBind(outServiceCreateDto.getOutService().getBind());
        outService.setAttributes(outServiceCreateDto.getOutService().getAttributes());
        outService.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(outService), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(newName);
        fileNode.setAsName(outService.getAsName());
        String targetFullPath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        Path iml = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeUtil.modifyFile(targetFullPath, fileNode, iml);
        return Restful.builder().msg("修改外部接口成功").build();
    }

}
