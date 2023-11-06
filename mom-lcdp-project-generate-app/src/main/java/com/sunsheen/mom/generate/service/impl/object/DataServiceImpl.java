package com.sunsheen.mom.generate.service.impl.object;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.DataMetadata;
import com.sunsheen.mom.generate.pojo.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataDto;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataSaveDto;
import com.sunsheen.mom.generate.pojo.enums.project.ProjectNodeEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.object.DataService;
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
    public Restful getAll(String projectName, String code) {
        File project = Paths.get(rootPath, projectName).toFile();

        return Restful.builder().msg("获取全部数据对象信息成功").build();
    }

    @Override
    public Restful create(DataSaveDto dataSaveDto) {
        String projectName = dataSaveDto.getProjectName();
        DataDto dataDto = dataSaveDto.getData();
        String code = dataDto.getCode();
        String fileName = code + ProjectConstants.SUFFIX_DATA_INFO;
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("数据对象已存在[根据物质编码检测],无法新增").build();
        }

        long dateTime = DateUtil.current();
        //组装meta
        DataMetadata.Meta meta = BeanUtil.copyProperties(dataDto, DataMetadata.Meta.class);
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        //组装source
        DataMetadata.Source source = new DataMetadata.Source();
        source.setAttributes(BeanUtil.copyToList(dataDto.getAttributes(), DataMetadata.Attribute.class));
        DataMetadata dataMetadata = new DataMetadata();
        dataMetadata.setModelVersion("1.0");
        dataMetadata.setMeta(meta);
        dataMetadata.setReference(new BaseMetadata.Reference());
        dataMetadata.setSource(source);
        FileUtil.writeString(JSON.toJSONString(dataMetadata), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("新建数据对象成功").build();
    }

    @Override
    public Restful update(DataSaveDto dataSaveDto) {
        String projectName = dataSaveDto.getProjectName();
        String oldCode = dataSaveDto.getCode();
        String fileName = oldCode + ProjectConstants.SUFFIX_DATA_INFO;
        File oldFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (!oldFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("数据对象不存在[根据物质编码检测],无法修改").build();
        }
        String text = FileUtil.readString(oldFile, CharsetUtil.CHARSET_UTF_8);
        DataMetadata dataMetadata = JSON.parseObject(text, DataMetadata.class);
        dataMetadata.getMeta().setName(dataSaveDto.getData().getName());
        dataMetadata.getMeta().setDescribe(dataSaveDto.getData().getDescribe());
        dataMetadata.getMeta().setUpdateTime(DateUtil.current());
        dataMetadata.getSource().setAttributes(BeanUtil.copyToList(dataSaveDto.getData().getAttributes(), DataMetadata.Attribute.class));
        return Restful.builder().msg("修改数据对象成功").build();
    }

}
