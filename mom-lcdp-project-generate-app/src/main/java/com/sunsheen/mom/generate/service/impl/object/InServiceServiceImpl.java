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
import com.sunsheen.mom.generate.pojo.enums.project.ProjectNodeEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.InServiceService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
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

    private final String rootPath;

    public InServiceServiceImpl(GlobalProperties globalProperties, DasRegistryApi dasRegistryApi) {
        this.globalProperties = globalProperties;
        this.dasRegistryApi = dasRegistryApi;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful getAll(String projectName, String sceneId) {
        File project = Paths.get(rootPath, projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        List<ProjectNodeDto.FileNode> fileNodes = ProjectUtil.findObjectFileBySceneId(path, sceneId, ProjectNodeEnums.in_service.name());
        List<InServiceDto> inServiceDtos = new ArrayList<>();
        for (ProjectNodeDto.FileNode fileNode : fileNodes) {
            File file = Paths.get(rootPath, fileNode.getFullPath()).toFile();
            if (file.isFile()) {
                String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                InServiceDto inServiceDto = JSON.parseObject(content, InServiceDto.class);
                inServiceDtos.add(inServiceDto);
            }
        }
        return Restful.builder().msg("获取全部内部接口信息成功").data(inServiceDtos).build();
    }

    @Override
    public Restful create(InServiceCreateDto inServiceCreateDto) {
        String sceneId = inServiceCreateDto.getId();
        File project = Paths.get(rootPath, inServiceCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        ProjectNodeDto in = ProjectUtil.findObjectNodeBySceneId(path, sceneId, ProjectNodeEnums.in_service.name());
        String fileName = inServiceCreateDto.getInService().getName() + ProjectManagerConstants.SUFFIX_IN_SERVICE_INFO;
        File file = Paths.get(rootPath, in.getFullPath(), fileName).toFile();

        long dateTime = DateUtil.current();
        String id = inServiceCreateDto.getInService().getId();
        if (StrUtil.isEmpty(inServiceCreateDto.getInService().getId())) {
            String id1 = StrUtil.uuid();
            inServiceCreateDto.getInService().setId(id1);
            id = id1;
        }
        for (InServiceDto.Attribute attribute : inServiceCreateDto.getInService().getAttributes()) {
            if (StrUtil.isEmpty(attribute.getId())) {
                attribute.setId(StrUtil.uuid());
            }
        }
        inServiceCreateDto.getInService().setUpdateTime(dateTime);
        inServiceCreateDto.getInService().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(inServiceCreateDto.getInService()), file, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(inServiceCreateDto.getInService().getAsName());
        newFileNode.setId(id);
        newFileNode.setVersion("1.0");
        ProjectNodeUtil.addFileToNode(project.getAbsolutePath(), in.getId(), newFileNode);
        return Restful.builder().msg("新建内部接口成功").build();
    }

    @Override
    public Restful update(InServiceCreateDto inServiceCreateDto) {
        String id = inServiceCreateDto.getId();
        String projectName = inServiceCreateDto.getProjectName();
        File project = Paths.get(rootPath, projectName).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String fullPath = ProjectNodeUtil.findFileFullPathById(path, id);
        File file = Paths.get(rootPath, fullPath).toFile();
        String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        InServiceDto inServiceDto = JSON.parseObject(content, InServiceDto.class);
        inServiceDto.setName(inServiceCreateDto.getInService().getName());
        String newName = inServiceDto.getName() + ProjectManagerConstants.SUFFIX_IN_SERVICE_INFO;
        inServiceDto.setAsName(inServiceCreateDto.getInService().getAsName());
        inServiceDto.setDescribe(inServiceCreateDto.getInService().getDescribe());
        inServiceDto.setBind(inServiceCreateDto.getInService().getBind());
        inServiceDto.setAttributes(inServiceCreateDto.getInService().getAttributes());
        inServiceDto.setUpdateTime(DateUtil.current());
        FileUtil.writeString(JSON.toJSONString(inServiceDto), file, CharsetUtil.CHARSET_UTF_8);
        //修改文件名字
        FileUtil.rename(file, newName, false);
        ProjectNodeUtil.modifyFileById(project.getAbsolutePath(), id, new ProjectNodeDto.FileNode(inServiceDto.getAsName(), newName));
        return Restful.builder().msg("修改内部接口成功").build();

    }

    @Override
    public Restful getDasService(String projectName) {
        List<DasServiceProviderDto> dasServiceProviderDto = dasRegistryApi.getProviders(projectName).getBody();
        return Restful.builder().msg("获取das服务成功").data(dasServiceProviderDto).build();
    }

}
