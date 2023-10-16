package com.sunsheen.mom.generate.service.impl.object;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataCreateDto;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.DataService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataServiceImpl implements DataService {


    private final GlobalProperties globalProperties;

    public DataServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful getAll(String projectName, String fullPath) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        List<DataDto> dataDtos = new ArrayList<>();
        String parent = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        File[] files = FileUtil.ls(parent);
        for (File file : files) {
            if (file.isFile()) {
                String fileName = file.getName();
                if (fileName.startsWith("DX.D")) {
                    String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                    DataDto dataDto = JSON.parseObject(content, DataDto.class);
                    dataDtos.add(dataDto);
                }
            }
        }
        return Restful.builder().msg("获取全部数据对象信息成功").data(dataDtos).build();
    }

    @Override
    public Restful create(DataCreateDto dataCreateDto) {
        String fullPath = dataCreateDto.getFullPath();
        File project = Paths.get(globalProperties.getProject().getRootPath(), dataCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fileName = dataCreateDto.getData().getName() + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_IN_SERVICE_INFO;
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER,
                fullPath, fileName).toFile();
        long dateTime = DateUtil.current();
        if (StrUtil.isEmpty(dataCreateDto.getData().getId())) {
            dataCreateDto.getData().setId(StrUtil.uuid().replace("-", ""));
        }
        for (DataDto.Attribute attribute : dataCreateDto.getData().getAttributes()) {
            if (StrUtil.isEmpty(attribute.getId())) {
                attribute.setId(StrUtil.uuid().replace("-", ""));
            }
        }
        dataCreateDto.getData().setFullPath(Paths.get(fullPath, fileName).toString());
        dataCreateDto.getData().setId(StrUtil.uuid().replace("-", ""));
        dataCreateDto.getData().setUpdateTime(dateTime);
        dataCreateDto.getData().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(dataCreateDto.getData()), file, CharsetUtil.CHARSET_UTF_8);
        String projectRelativePath = Paths.get(dataCreateDto.getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        ProjectNodeUtil.updateDotProject(project.getAbsolutePath(), projectRelativePath, fileName, dataCreateDto.getData().getAsName());
        return Restful.builder().msg("新建数据对象成功").build();
    }

    @Override
    public Restful update(DataCreateDto dataCreateDto) {
        String fullPath = dataCreateDto.getFullPath();
        String projectName = dataCreateDto.getProjectName();
        File project = Paths.get(globalProperties.getProject().getRootPath(), projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        DataDto dataDto = JSON.parseObject(content, DataDto.class);
        dataDto.setName(dataCreateDto.getData().getName());
        String fileName = Paths.get(fullPath).getFileName().toString();
        String newName = dataDto.getName() + fileName.substring(fileName.indexOf("_"));
        dataDto.setFullPath(Paths.get(Paths.get(fullPath).getParent().toString(), newName).toString());
        dataDto.setAsName(dataCreateDto.getData().getAsName());
        dataDto.setDescribe(dataCreateDto.getData().getDescribe());
        dataDto.setAttributes(dataCreateDto.getData().getAttributes());
        dataDto.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(dataDto), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(newName);
        fileNode.setAsName(dataDto.getAsName());
        String targetFullPath = Paths.get(projectName, ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        Path iml = Paths.get(globalProperties.getProject().getRootPath(), projectName, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeUtil.modifyFile(targetFullPath, fileNode, iml);
        return Restful.builder().msg("修改数据对象成功").build();
    }

}
