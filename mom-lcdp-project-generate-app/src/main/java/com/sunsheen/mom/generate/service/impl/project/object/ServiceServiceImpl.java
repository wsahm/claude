package com.sunsheen.mom.generate.service.impl.project.object;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.pojo.dto.das.DasServiceProviderDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.object.ServiceDto;
import com.sunsheen.mom.generate.pojo.vo.ObjectReferenceVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ServiceService;
import com.sunsheen.mom.generate.utils.ObjectDataUtil;
import com.sunsheen.mom.generate.utils.OmlUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;

@Service
public class ServiceServiceImpl implements ServiceService {

    private final RegistryApi registryApi;

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public ServiceServiceImpl(GlobalProperties globalProperties, RegistryApi registryApi) {
        this.globalProperties = globalProperties;
        this.registryApi = registryApi;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful getAll(String projectName, String parentCode) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        List<ObjectDataMetadata.Service> services = new ArrayList<>();
        if (parentCode.startsWith(Constants.SCENE_UNIT_CODE_PREFIX_DY)) {
            String sceneCode = OmlUtil.findBelong(frontWork, frontName, parentCode);
            File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, sceneCode,
                    sceneCode + Constants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            services = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource)
                    .map(SceneMetadata.Source::getFlowData).map(stringFlowDataMap -> {
                        return stringFlowDataMap.getOrDefault(parentCode, new ObjectDataMetadata()).getService();
                    }).orElse(new ArrayList<>());
        } else if (parentCode.startsWith(Constants.SCENE_CODE_PREFIX_CJ)) {
            File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, parentCode,
                    parentCode + Constants.SUFFIX_SCEN_INFO).toFile();
            String text = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
            SceneMetadata sceneMetadata = JSON.parseObject(text, SceneMetadata.class);
            services = Optional.ofNullable(sceneMetadata).map(SceneMetadata::getSource)
                    .map(SceneMetadata.Source::getObjectData).map(stringFlowDataMap -> {
                        return stringFlowDataMap.getService();
                    }).orElse(new ArrayList<>());
        }
        List<ServiceDto.ServiceContent> serviceContents = new ArrayList<>();
        for (ObjectDataMetadata.Service service : services) {
            String code = service.getCode();
            File file1 = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER,
                    Constants.MODEL_DIR, code + Constants.SUFFIX_SERVICE_INFO).toFile();
            File file1 = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER,
                    Constants.OBJECT_DIR, code + Constants.SUFFIX_SERVICE_INFO).toFile();
            String text1 = FileUtil.readString(file1, CharsetUtil.CHARSET_UTF_8);
            ServiceMetadata serviceMetadata = JSON.parseObject(text1, ServiceMetadata.class);
            ServiceMetadata.Meta meta = serviceMetadata.getMeta();
            ServiceDto.ServiceContent serviceContent = BeanUtil.copyProperties(meta, ServiceDto.ServiceContent.class);
            ServiceMetadata.Source source = serviceMetadata.getSource();
            serviceContent.setBind(source.getBind());
            serviceContent.setType(service.getType());
            serviceContent.setAppCode(source.getAppCode());
            List<ServiceDto.Attribute> attributes = BeanUtil.copyToList(source.getAttribute(),
                    ServiceDto.Attribute.class);
            serviceContent.setAttributes(attributes);
            serviceContents.add(serviceContent);
        }

        return Restful.builder().msg("获取全部内部接口信息成功").data(serviceContents).build();
    }

    @Override
    public Restful create(ServiceDto serviceSaveDto) {
        String projectName = serviceSaveDto.getProjectName();
        ServiceDto.ServiceContent serviceContent = serviceSaveDto.getService();
        String code = serviceContent.getCode();
        String parentCode = serviceSaveDto.getParentCode();
        String fileName = code + Constants.SUFFIX_SERVICE_INFO;

        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File file = Paths
                .get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, fileName)
                .get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.OBJECT_DIR, fileName)
                .toFile();
        if (file.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("服务接口对象已存在[根据物质编码检测],无法新增").build();
        }
        long dateTime = DateUtil.current();
        // 组装meta
        ServiceMetadata.Meta meta = BeanUtil.copyProperties(serviceContent, ServiceMetadata.Meta.class);
        meta.setVersion("1.0");
        meta.setCreateTime(dateTime);
        meta.setUpdateTime(dateTime);
        // 组装source
        ServiceMetadata.Source source = new ServiceMetadata.Source();
        source.setBind(serviceContent.getBind());
        source.setAppCode(serviceContent.getAppCode());
        source.setAttribute(BeanUtil.copyToList(serviceContent.getAttributes(), ServiceMetadata.Attribute.class));
        ServiceMetadata serviceMetadata = new ServiceMetadata();
        serviceMetadata.setModelVersion("1.0");
        serviceMetadata.setMeta(meta);
        serviceMetadata.setReference(new BaseMetadata.Reference());
        serviceMetadata.setSource(source);
        FileUtil.writeString(JSON.toJSONString(serviceMetadata), file, CharsetUtil.CHARSET_UTF_8);
        // 更新场景对于接口对象的引用关系
        ObjectDataUtil.addSceneObject(frontWork, frontName, CollUtil.newArrayList(code), serviceContent.getType(),
                parentCode, null);
        return Restful.builder().msg("新建服务接口成功").build();
    }

    @Override
    public Restful update(ServiceDto serviceSaveDto) {
        String projectName = serviceSaveDto.getProjectName();
        String oldCode = serviceSaveDto.getCode();
        String fileName = oldCode + Constants.SUFFIX_SERVICE_INFO;
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File oldFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.OBJECT_DIR, fileName).toFile();
        File oldFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR, fileName).toFile();
        if (!oldFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("服务接口不存在[根据物质编码检测],无法修改").build();
        }
        String text = FileUtil.readString(oldFile, CharsetUtil.CHARSET_UTF_8);
        ServiceMetadata serviceMetadata = JSON.parseObject(text, ServiceMetadata.class);
        serviceMetadata.getMeta().setName(serviceSaveDto.getService().getName());
        serviceMetadata.getMeta().setDescribe(serviceSaveDto.getService().getDescribe());
        serviceMetadata.getMeta().setUpdateTime(DateUtil.current());
        serviceMetadata.getSource().setAttribute(BeanUtil.copyToList(serviceSaveDto.getService().getAttributes(), ServiceMetadata.Attribute.class));
        String bind = serviceSaveDto.getService().getBind();
        String appCode = serviceSaveDto.getService().getAppCode();
        if (StrUtil.isNotEmpty(bind)) {
            serviceMetadata.getSource().setBind(bind);
        }
        if (StrUtil.isNotEmpty(appCode)) {
            serviceMetadata.getSource().setAppCode(appCode);
        }
        FileUtil.writeString(JSON.toJSONString(serviceMetadata), oldFile, CharsetUtil.CHARSET_UTF_8);
        return Restful.builder().msg("服务接口修改成功").build();
    }

    @Override
    public Restful getDasService(String projectName) {
    	String appCode = projectName + "-backend";
        String regex = "http://(\\d+\\.\\d+\\.\\d+\\.\\d+):(\\d+)";
        //String newBaseUrl = globalProperties.getGateway().getUrl();
        DasResponse dasResponse = registryApi.getProviders(appCode).getBody();
        if (dasResponse.getStatus()) {
            List<DasServiceProviderDto> dasServiceProviderDtos = JSON.parseArray(dasResponse.getData().toString(),
                    DasServiceProviderDto.class);
            List<DasServiceProviderDto> result = new ArrayList<>();
            for (DasServiceProviderDto dasServiceProviderDto : dasServiceProviderDtos) {
                if (!result.contains(dasServiceProviderDto) && !isDasApp(dasServiceProviderDto.getAppCode())) {
                	for (DasServiceProviderDto.ApiInfo apiInfo : dasServiceProviderDto.getRest()) {
                        String updatedUrl = ReUtil.replaceAll(apiInfo.getInterfaceName(), regex, "");
                        apiInfo.setInterfaceName(updatedUrl);
                    }
                    for (DasServiceProviderDto.ApiInfo apiInfo : dasServiceProviderDto.getComponent()) {
                        String updatedUrl = ReUtil.replaceAll(apiInfo.getInterfaceName(), regex, "");
                        apiInfo.setInterfaceName(updatedUrl);
                    }
                    result.add(dasServiceProviderDto);
                }
            }
            return Restful.builder().msg("获取服务成功").data(result).build();
        }
        return Restful.builder().code(Restful.CODE_ERROR).msg("获取服务失败").build();
    }

    @Override
    public Restful findReference(String projectName, String code) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        Path path = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER);
        List<ObjectReferenceVo> objectReferenceVos = ObjectDataUtil.findReference(path, code);
        return Restful.builder().msg("检索引用关系成功").data(objectReferenceVos).build();
    }

    @Override
    public Restful delete(String projectName, String code, List<String> reference) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.OBJECT_DIR,
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_FOLDER, Constants.MODEL_DIR,
                code + Constants.SUFFIX_SERVICE_INFO).toFile();
        if (file.exists()) {
            // 删除文件
            FileUtil.del(file);
        }
        // 剔除此文件所关联的
        if (CollUtil.isNotEmpty(reference)) {
            ObjectDataUtil.delObjectDataByReference(frontWork, frontName, code, reference);
        }
        return Restful.builder().msg("数据对象删除成功").build();
    }

    private boolean isDasApp(String appCode) {
        List<String> dasAppCode = globalProperties.getDasApp();
        if (dasAppCode.contains(appCode)) {
            return true;
        }
        return false;
    }

}
