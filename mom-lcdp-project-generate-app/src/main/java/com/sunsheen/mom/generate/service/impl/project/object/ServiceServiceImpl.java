package com.sunsheen.mom.generate.service.impl.project.object;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.DasRegistryApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.dto.DasServiceProviderDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceSaveDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ServiceService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;

@Service
public class ServiceServiceImpl implements ServiceService {


    private final DasRegistryApi dasRegistryApi;

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public ServiceServiceImpl(GlobalProperties globalProperties, DasRegistryApi dasRegistryApi) {
        this.globalProperties = globalProperties;
        this.dasRegistryApi = dasRegistryApi;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful getAll(String projectName, String sceneId) {
        return Restful.builder().msg("获取全部内部接口信息成功").build();
    }

    @Override
    public Restful create(ServiceSaveDto serviceSaveDto) {
        String projectName = serviceSaveDto.getProjectName();
        ServiceDto serviceDto = serviceSaveDto.getService();
        String code = serviceDto.getCode();
        String fileName = code + ProjectConstants.SUFFIX_SERVICE_INFO;
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("服务接口对象已存在[根据物质编码检测],无法新增").build();
        }

        long dateTime = DateUtil.current();
        //组装meta
        ServiceMetadata.Meta meta = BeanUtil.copyProperties(serviceDto, ServiceMetadata.Meta.class);
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        //组装source
        ServiceMetadata.Source source = new ServiceMetadata.Source();
        source.setAttribute(BeanUtil.copyToList(serviceDto.getAttributes(), ServiceMetadata.Attribute.class));
        ServiceMetadata serviceMetadata = new ServiceMetadata();
        serviceMetadata.setModelVersion("1.0");
        serviceMetadata.setMeta(meta);
        serviceMetadata.setReference(new BaseMetadata.Reference());
        serviceMetadata.setSource(source);
        FileUtil.writeString(JSON.toJSONString(serviceMetadata), file, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("新建服务接口成功").build();
    }

    @Override
    public Restful update(ServiceSaveDto serviceSaveDto) {
        String projectName = serviceSaveDto.getProjectName();
        String oldCode = serviceSaveDto.getCode();
        String fileName = oldCode + ProjectConstants.SUFFIX_SERVICE_INFO;
        File oldFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, ProjectConstants.OBJECT_DIRECTORY, fileName).toFile();
        if (!oldFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("服务接口不存在[根据物质编码检测],无法修改").build();
        }
        String text = FileUtil.readString(oldFile, CharsetUtil.CHARSET_UTF_8);
        ServiceMetadata serviceMetadata = JSON.parseObject(text, ServiceMetadata.class);
        serviceMetadata.getMeta().setName(serviceSaveDto.getService().getName());
        serviceMetadata.getMeta().setDescribe(serviceSaveDto.getService().getDescribe());
        serviceMetadata.getMeta().setUpdateTime(DateUtil.current());
        serviceMetadata.getSource().setAttribute(BeanUtil.copyToList(serviceSaveDto.getService().getAttributes(), ServiceMetadata.Attribute.class));
        return Restful.builder().msg("服务接口接口成功").build();

    }

    @Override
    public Restful getDasService(String projectName) {
        List<DasServiceProviderDto> dasServiceProviderDto = dasRegistryApi.getProviders(projectName).getBody();
        return Restful.builder().msg("获取das服务成功").data(dasServiceProviderDto).build();
    }

}
