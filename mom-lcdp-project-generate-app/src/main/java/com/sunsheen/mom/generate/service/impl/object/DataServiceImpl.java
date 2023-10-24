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
import com.sunsheen.mom.generate.pojo.enums.project.ProjectNodeEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.DataService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataServiceImpl implements DataService {


    private final GlobalProperties globalProperties;

    private final String rootPath;

    public DataServiceImpl(GlobalProperties globalProperties) {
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
        List<ProjectNodeDto.FileNode> fileNodes = ProjectUtil.findObjectFileBySceneId(path, sceneId, ProjectNodeEnums.data.name());
        List<DataDto> dataDtos = new ArrayList<>();
        for (ProjectNodeDto.FileNode fileNode : fileNodes) {
            File file = Paths.get(rootPath, fileNode.getFullPath()).toFile();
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
        String sceneId = dataCreateDto.getId();
        File project = Paths.get(rootPath, dataCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto data = ProjectUtil.findObjectNodeBySceneId(path, sceneId, ProjectNodeEnums.data.name());
        String fileName = dataCreateDto.getData().getName() + ProjectManagerConstants.SUFFIX_DATA_INFO;
        File file = Paths.get(rootPath, data.getFullPath(), fileName).toFile();
        long dateTime = DateUtil.current();
        String id = dataCreateDto.getData().getId();
        if (StrUtil.isEmpty(dataCreateDto.getData().getId())) {
            String id1 = StrUtil.uuid();
            dataCreateDto.getData().setId(id1);
            id = id1;
        }
        for (DataDto.Attribute attribute : dataCreateDto.getData().getAttributes()) {
            if (StrUtil.isEmpty(attribute.getId())) {
                attribute.setId(StrUtil.uuid());
            }
        }
        dataCreateDto.getData().setUpdateTime(dateTime);
        dataCreateDto.getData().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(dataCreateDto.getData()), file, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(dataCreateDto.getData().getAsName());
        newFileNode.setId(id);
        newFileNode.setVersion("1.0");
        ProjectNodeUtil.addFileToNode(project.getAbsolutePath(), data.getId(), newFileNode);
        return Restful.builder().msg("新建数据对象成功").build();
    }

    @Override
    public Restful update(DataCreateDto dataCreateDto) {
        String id = dataCreateDto.getId();
        String projectName = dataCreateDto.getProjectName();
        File project = Paths.get(rootPath, projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectNodeUtil.findFileFullPathById(path, id);
        File file = Paths.get(rootPath, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        DataDto dataDto = JSON.parseObject(content, DataDto.class);
        dataDto.setName(dataCreateDto.getData().getName());
        String newName = dataDto.getName() + ProjectManagerConstants.SUFFIX_DATA_INFO;
        dataDto.setAsName(dataCreateDto.getData().getAsName());
        dataDto.setDescribe(dataCreateDto.getData().getDescribe());
        dataDto.setAttributes(dataCreateDto.getData().getAttributes());
        dataDto.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(dataDto), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeUtil.modifyFileById(project.getAbsolutePath(), id, new ProjectNodeDto.FileNode(dataDto.getAsName(), newName));
        return Restful.builder().msg("修改数据对象成功").build();
    }

}
