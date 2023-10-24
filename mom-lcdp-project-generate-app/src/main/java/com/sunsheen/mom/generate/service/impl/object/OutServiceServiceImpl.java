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
import com.sunsheen.mom.generate.pojo.enums.project.ProjectNodeEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.OutServiceService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class OutServiceServiceImpl implements OutServiceService {


    private final GlobalProperties globalProperties;

    private final String rootPath;

    public OutServiceServiceImpl(GlobalProperties globalProperties) {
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
        List<ProjectNodeDto.FileNode> fileNodes = ProjectUtil.findObjectFileBySceneId(path, sceneId, ProjectNodeEnums.out_service.name());
        List<OutServiceDto> outServiceDtos = new ArrayList<>();
        for (ProjectNodeDto.FileNode fileNode : fileNodes) {
            File file = Paths.get(rootPath, fileNode.getFullPath()).toFile();
            if (file.isFile()) {
                String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                OutServiceDto outServiceDto = JSON.parseObject(content, OutServiceDto.class);
                outServiceDtos.add(outServiceDto);
            }
        }
        return Restful.builder().msg("获取全部外部接口信息成功").data(outServiceDtos).build();
    }

    @Override
    public Restful create(OutServiceCreateDto outServiceCreateDto) {
        String sceneId = outServiceCreateDto.getId();
        File project = Paths.get(rootPath, outServiceCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto out = ProjectUtil.findObjectNodeBySceneId(path, sceneId, ProjectNodeEnums.out_service.name());
        String fileName = outServiceCreateDto.getOutService().getName() + ProjectManagerConstants.SUFFIX_OUT_SERVICE_INFO;
        File file = Paths.get(rootPath, out.getFullPath(), fileName).toFile();
        long dateTime = DateUtil.current();
        String id = outServiceCreateDto.getOutService().getId();
        if (StrUtil.isEmpty(outServiceCreateDto.getOutService().getId())) {
            String id1 = StrUtil.uuid();
            outServiceCreateDto.getOutService().setId(id1);
            id = id1;
        }
        for (OutServiceDto.Attribute attribute : outServiceCreateDto.getOutService().getAttributes()) {
            if (StrUtil.isEmpty(attribute.getId())) {
                attribute.setId(StrUtil.uuid());
            }
        }
        outServiceCreateDto.getOutService().setUpdateTime(dateTime);
        outServiceCreateDto.getOutService().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(outServiceCreateDto.getOutService()), file, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(outServiceCreateDto.getOutService().getAsName());
        newFileNode.setId(id);
        newFileNode.setVersion("1.0");
        ProjectNodeUtil.addFileToNode(project.getAbsolutePath(), out.getId(), newFileNode);
        return Restful.builder().msg("新建外部接口成功").build();
    }

    @Override
    public Restful update(OutServiceCreateDto outServiceCreateDto) {
        String id = outServiceCreateDto.getId();
        String projectName = outServiceCreateDto.getProjectName();
        File project = Paths.get(rootPath, projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }

        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectNodeUtil.findFileFullPathById(path, id);
        File file = Paths.get(rootPath, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        OutServiceDto outServiceDto = JSON.parseObject(content, OutServiceDto.class);
        outServiceDto.setName(outServiceCreateDto.getOutService().getName());
        String newName = outServiceDto.getName() + ProjectManagerConstants.SUFFIX_OUT_SERVICE_INFO;
        outServiceDto.setAsName(outServiceCreateDto.getOutService().getAsName());
        outServiceDto.setDescribe(outServiceCreateDto.getOutService().getDescribe());
        outServiceDto.setBind(outServiceCreateDto.getOutService().getBind());
        outServiceDto.setAttributes(outServiceCreateDto.getOutService().getAttributes());
        outServiceDto.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(outServiceDto), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeUtil.modifyFileById(project.getAbsolutePath(), id, new ProjectNodeDto.FileNode(outServiceDto.getAsName(), newName));
        return Restful.builder().msg("修改外部接口成功").build();
    }

}
