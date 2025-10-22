/**
 *
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import cn.hutool.core.bean.BeanUtil;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.api.ContainerApi;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.common.pojo.dto.das.EntityDto;
import com.sunsheen.mom.common.pojo.dto.das.ResultDto;
import com.sunsheen.mom.generate.pojo.dto.container.QueryProjectPackageDto;
import com.sunsheen.mom.generate.pojo.dto.container.ServiceDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.AppDeployPackageDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.ManagerNodeCreateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsTagService;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import org.springframework.core.io.Resource;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchServiceImpl
 */
@Service
public class VcsTagServiceImpl implements VcsTagService {

    private final RepositoryTagService repositoryTagService;

    private final RepositoryBranchService repositoryBranchService;

    private final RegistryApi registryApi;

    private final GlobalProperties globalProperties;

    private final JenkinsProperties jenkinsProperties;
    private final ContainerApi containerApi;


    public VcsTagServiceImpl(@Nullable RepositoryTagService repositoryTagService, @Nullable RepositoryBranchService repositoryBranchService,
                             RegistryApi registryApi, GlobalProperties globalProperties, @Nullable JenkinsProperties jenkinsProperties, ContainerApi containerApi) {
        this.repositoryTagService = repositoryTagService;
        this.repositoryBranchService = repositoryBranchService;
        this.registryApi = registryApi;
        this.globalProperties = globalProperties;
        this.jenkinsProperties = jenkinsProperties;
        this.containerApi = containerApi;
    }

    @Override
    public Restful getManagerNodes(String token, String refreshToken, Integer type) {
        if (type == 1) {
            ResultDto data = registryApi.getManageNodes(token, refreshToken).getBody();
            return Restful.builder().data(data.getData()).count(data.getCount()).build();
        }
        Entity<List<ServiceDto>> services = containerApi.getServices();
        if (Entity.isError(services)) {
            return Restful.error(services.getMsg());
        }
        List<Map<String, String>> list = services.getData().stream().map(item -> {
            return Map.of("ip", item.getControlNode(),
                    "appId", item.getControlNode(),
                    "userName", item.getClusterName());
        }).toList();
        return Restful.builder().data(list).count(list.size()).build();
    }
    @Override
    public Restful addManagerNode(ManagerNodeCreateDto managerNodeCreateDto, String token, String refreshToken) {
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        formData.add("host", managerNodeCreateDto.getHost());
        formData.add("port", managerNodeCreateDto.getPort());
        formData.add("userName", managerNodeCreateDto.getUserName());
        formData.add("password", managerNodeCreateDto.getPassword());
        formData.add("appRepo", managerNodeCreateDto.getAppRepo());
        formData.add("jdkLocation", managerNodeCreateDto.getJdkLocation());
        String result = registryApi.addManageNode(formData, token, refreshToken).getBody();
        return Restful.builder().data(result).build();
    }

    private String getProjectName(String projectName, Integer type) {
        if (type.equals(2)) {
            return StringFactory.getProjectBackendName(projectName);
        }
        if (type.equals(3)) {
            return StringFactory.getProjectFrontContainer(projectName);
        }
        if (type.equals(4)) {
            return StringFactory.getProjectBackendContainer(projectName);
        }
        return StringFactory.getProjectFrontName(projectName);
    }

    @Override
    public Restful getDeployPackage(String projectName, Integer type) {
        String typeId = jenkinsProperties.getParams().getAppTypeId();
        String name = getProjectName(projectName, type);
        // 如果是容器需要从另外接口获取
        if (type.equals(4) || type.equals(3)) {
            Entity<List<QueryProjectPackageDto>> entity = containerApi.queryProjectPackage(name);
            if (Entity.isError(entity)) {
                return Restful.error(entity.getMsg());
            }
            List<AppDeployPackageDto> list = entity.getData().stream().map(item -> {
                AppDeployPackageDto dto = new AppDeployPackageDto();
                dto.setProjectName(projectName);
                dto.setId(item.getDigest());
                dto.setFileName(item.getRepositoryName());
                long time = Instant.parse(item.getPushTime() + "z").toEpochMilli() / 1000;
                dto.setCreateTime(time);
                dto.setUpdateTime(time);
                return dto;
            }).toList();
            return Restful.builder().data(list).count(list.size()).build();
        }
        ResultDto result = registryApi.getMomApp(1, 1000, name, typeId).getBody();
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) result.getData();
        List<AppDeployPackageDto> resultData = new ArrayList<>();
        for (Map<String, Object> data : dataList) {
        	String appId = data.getOrDefault("id", "").toString();
        	List<Map<String, Object>> versionData = (List<Map<String, Object>>) registryApi.getAppVersion(1, 1000, appId).getBody().getData();
        	for (Map<String, Object> versionMap: versionData) {
        		AppDeployPackageDto appDeployPackageDto =BeanUtil.toBean(versionMap, AppDeployPackageDto.class);
        		appDeployPackageDto.setProjectName(projectName);
        		resultData.add(appDeployPackageDto);
        	}
        }
        return Restful.builder().data(resultData).count(resultData.size()).build();
    }

    @Override
    public Restful deleteDeployPackage(String appId, String repositoryName) {
        if (appId.startsWith("sha256:")) {
            Entity<?> entity = containerApi.deleteImage(appId, repositoryName);
            if (Entity.isError(entity)) {
                return Restful.error(entity.getMsg());
            }
            return Restful.ok("删除成功");
        }
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        formData.add("id", appId);
        String msg = registryApi.deleteDeployPackage(formData).getBody();
        return Restful.builder().data(msg).build();
    }

    @Override
    public Restful deploy(String appId, String id, String fileName, Integer type) {
        if (type.equals(2)) {
            Entity<?> entity = containerApi.deployPackage(fileName, id, appId);
            if (Entity.isError(entity)) {
                return Restful.error(entity.getMsg());
            }
            return Restful.ok("部署成功");
        }

        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();

        formData.add("id", id);
        formData.add("appId", appId);
        formData.add("fileName", fileName);
        EntityDto entity = registryApi.deployPackage(formData).getBody();
        if (entity.getStatus()) {
            return Restful.builder().build();
        }
        return Restful.builder().code(Restful.CODE_ERROR).build();
    }

    @Override
    public Restful<File> download(String projectName, String appId, Integer type) {
        Resource resource = null;
        if (type.equals(4) || type.equals(3)) {
            String name = getProjectName(projectName, type);
            resource = containerApi.downloadDeployPackage(name, appId);
        }else {
            resource = registryApi.downloadDeployPackage(appId);
        }
        try {
            File file = FileUtil.writeFromStream(resource.getInputStream(), Paths.get(globalProperties.getProject().getRootPath(), "temp", resource.getFilename()).toFile());
            return Restful.okWithData(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


}
