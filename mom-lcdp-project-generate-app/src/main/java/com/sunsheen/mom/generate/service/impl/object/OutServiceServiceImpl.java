package com.sunsheen.mom.generate.service.impl.object;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceCreateDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.OutServiceService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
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
        List<InServiceDto> inServiceDtos = new ArrayList<>();
        String parent = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toString();
        File[] files = FileUtil.ls(parent);
        for (File file : files) {
            if (file.isFile()) {
                String fileName = file.getName();
                if (fileName.startsWith("DX.O")) {
                    String content = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
                    InServiceDto inServiceDto = JSON.parseObject(content, InServiceDto.class);
                    inServiceDtos.add(inServiceDto);
                }
            }
        }
        return Restful.builder().msg("获取全部外部接口信息成功").data(inServiceDtos).build();
    }

    @Override
    public Restful create(OutServiceCreateDto outServiceCreateDto) {
        File project = Paths.get(globalProperties.getProject().getRootPath(), outServiceCreateDto.getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String fileName = outServiceCreateDto.getOutService().getName() + "_" + DateUtil.current() + ProjectManagerConstants.SUFFIX_OUT_SERVICE_INFO;
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER,
                outServiceCreateDto.getFullPath(), fileName).toFile();
        long dateTime = DateUtil.current();
        if (StrUtil.isEmpty(outServiceCreateDto.getOutService().getId())) {
            outServiceCreateDto.getOutService().setId(StrUtil.uuid().replace("-", ""));
        }
        for (OutServiceDto.Attribute attribute : outServiceCreateDto.getOutService().getAttributes()) {
            if (StrUtil.isEmpty(attribute.getId())) {
                attribute.setId(StrUtil.uuid().replace("-", ""));
            }
        }
        outServiceCreateDto.getOutService().setUpdateTime(dateTime);
        outServiceCreateDto.getOutService().setCreateTime(dateTime);
        FileUtil.writeString(JSON.toJSONString(outServiceCreateDto.getOutService()), file, CharsetUtil.CHARSET_UTF_8);
        String projectRelativePath = Paths.get(outServiceCreateDto.getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, outServiceCreateDto.getFullPath()).toString();
        ProjectNodeUtil.updateDotProject(project.getAbsolutePath(), projectRelativePath, fileName, outServiceCreateDto.getOutService().getAsName());
        return Restful.builder().msg("新建外部接口成功").build();
    }

    @Override
    public Restful update(OutServiceCreateDto outServiceCreateDto) {
        return null;
    }

}
