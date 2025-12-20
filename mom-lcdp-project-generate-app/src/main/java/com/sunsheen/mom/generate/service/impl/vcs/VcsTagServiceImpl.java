/**
 *
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ZipUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.api.ContainerApi;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.common.pojo.dto.das.EntityDto;
import com.sunsheen.mom.common.pojo.dto.das.ResultDto;
import com.sunsheen.mom.generate.pojo.dto.container.QueryProjectPackageDto;
import com.sunsheen.mom.generate.pojo.dto.container.ServiceDto;
import com.sunsheen.mom.generate.pojo.dto.project.DeployProcessDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.AppDeployPackageDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.ManagerNodeCreateDto;
import com.sunsheen.mom.generate.pojo.entity.DeployPrecessEntity;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;
import com.sunsheen.mom.generate.pojo.vo.UploadFileVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.repository.DeployPrecessRepository;
import com.sunsheen.mom.generate.repository.DeployRecordRepository;
import com.sunsheen.mom.generate.service.DeployProcessService;
import com.sunsheen.mom.generate.service.FileServerService;
import com.sunsheen.mom.generate.service.VcsTagService;
import com.sunsheen.mom.generate.utils.IpUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.core.io.Resource;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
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
@Slf4j
@Service
public class VcsTagServiceImpl implements VcsTagService {

    private final RepositoryTagService repositoryTagService;

    private final RepositoryBranchService repositoryBranchService;

    private final RegistryApi registryApi;

    private final GlobalProperties globalProperties;

    private final JenkinsProperties jenkinsProperties;
    private final ContainerApi containerApi;
    private final DeployRecordRepository deployRecordRepository;
    private final DeployProcessService deployProcessService;

    private final FileServerService fileServerService;

    @Value("${mom.deploy.momgksinkUrl}")
    private String momgksinkUrl;
    @Value("${mom.deploy.managerUrl}")
    private String managerUrl;



    public VcsTagServiceImpl(@Nullable RepositoryTagService repositoryTagService, @Nullable RepositoryBranchService repositoryBranchService,
                             RegistryApi registryApi, GlobalProperties globalProperties, @Nullable JenkinsProperties jenkinsProperties,
                             ContainerApi containerApi, DeployRecordRepository deployRecordRepository, DeployProcessService deployProcessService,
                             FileServerService fileServerService) {
        this.repositoryTagService = repositoryTagService;
        this.repositoryBranchService = repositoryBranchService;
        this.registryApi = registryApi;
        this.globalProperties = globalProperties;
        this.jenkinsProperties = jenkinsProperties;
        this.containerApi = containerApi;
        this.deployRecordRepository = deployRecordRepository;
        this.deployProcessService = deployProcessService;
        this.fileServerService = fileServerService;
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

    @Override
    public Restful deployIndustrial(String appId, String projectName, Integer type) throws UnknownHostException {
        // 记录部署
        DeployRecordEntity record = new DeployRecordEntity();
        record.setId(IdUtil.getSnowflakeNextIdStr());
        record.setCreateTime(System.currentTimeMillis());
        record.setProjectName(projectName);
        record.setStatus(1);
        record.setType(2);
        record.setDeployPackageId(appId);
        deployRecordRepository.save(record);
        // 生成部署流程
        DeployPrecessEntity precess = initDeployIndustrialPrecess(record.getId());
        // 记录开始部署
        precess.setStatus(1);
        precess.setIp(InetAddress.getLocalHost().getHostAddress());
        precess.setStartRemark("开始上传部署包");
        precess.setStartTime(System.currentTimeMillis());
        deployProcessService.save(precess);
        // 异步去写
        Thread.startVirtualThread(() -> {
            try {
                File packageFile = null;
                try {
                    // 先下载部署包
                    File jarFile = download(projectName, appId, type).getData();
                    // 压缩
                    packageFile = ZipUtil.zip(jarFile);
                }catch (Exception e) {
                    // 记录失败
                    record.setStatus(3);
                    precess.setStatus(3);
                    precess.setFinishRemark("上传部署包失败，原因：" + e.getMessage());
                    precess.setFinishTime(System.currentTimeMillis());
                    deployRecordRepository.save(record);
                    deployProcessService.save(precess);
                    return;
                }
                precess.setStatus(2);
                precess.setFinishRemark("上传部署包成功");
                precess.setFinishTime(System.currentTimeMillis());
                deployProcessService.save(precess);

                // 写两网交换平台的前置系统日志
                DeployProcessDto dto = new DeployProcessDto();
                dto.setIp("172.18.130.105");
                dto.setStage(2);
                dto.setDeployRecordId(record.getId());
                dto.setStatus(1);
                dto.setStartTime(System.currentTimeMillis());
                dto.setStartRemark("开始两网传输");
                deployProcessService.save(dto);
                try {
                    // 将文件保存到本平台资源下
                    Restful<UploadFileVo> restful = fileServerService.upload(projectName, "deploy", packageFile);
                    if (!restful.isSuccess()) {
                        throw new DasException(restful.getMsg());
                    }
                    UploadFileVo vo = restful.getData();
                    String url = globalProperties.getGateway().getUrl() + "/project-manager-vue/file/" + projectName + "/deploy/" + vo.getFileKey();
                    // 调用两网交换平台接口
                    Map<String, Object> data = Map.of("bKey", record.getId(), "filePath", "", "fileUrl", url,
                            "auditMap", "",
                            "BData", Map.of("fileSendUrl", managerUrl, "fileSendMsgUrl", "", "projectName", projectName));
                    HttpUtil.post(momgksinkUrl, JSON.toJSONString(data));
                }catch (Exception e) {
                    dto.setStatus(3);
                    dto.setFinishTime(System.currentTimeMillis());
                    dto.setFinishRemark("两网传输失败，原因：" + e.getMessage());
                    deployProcessService.save(dto);
                    return;
                }
                dto.setStatus(2);
                dto.setFinishTime(System.currentTimeMillis());
                dto.setFinishRemark("两网传输结束");
                deployProcessService.save(dto);
            }catch (Exception e) {
                log.error("工控网部署失败，原因：{}", e.getMessage());
            }
        });

        return Restful.ok("下发成功", record.getId());
    }

    /**
     * 初始化部署流程
     */
    private DeployPrecessEntity initDeployIndustrialPrecess(String recordId) {
        DeployPrecessEntity precess1 = new DeployPrecessEntity();
        precess1.setId(IdUtil.getSnowflakeNextIdStr());
        precess1.setDeployRecordId(recordId);
        precess1.setCreateTime(System.currentTimeMillis());
        precess1.setStatus(0);
        precess1.setStage(1);
        precess1.setName("MOM低代码平台");

        DeployPrecessEntity precess2 = new DeployPrecessEntity();
        precess2.setId(IdUtil.getSnowflakeNextIdStr());
        precess2.setDeployRecordId(recordId);
        precess2.setCreateTime(System.currentTimeMillis());
        precess2.setStatus(0);
        precess2.setStage(2);
        precess2.setName("两网交换平台前置系统");

        DeployPrecessEntity precess3 = new DeployPrecessEntity();
        precess3.setId(IdUtil.getSnowflakeNextIdStr());
        precess3.setDeployRecordId(recordId);
        precess3.setCreateTime(System.currentTimeMillis());
        precess3.setStatus(0);
        precess3.setStage(3);
        precess3.setName("两网交换平台后置系统");

        DeployPrecessEntity precess4 = new DeployPrecessEntity();
        precess4.setId(IdUtil.getSnowflakeNextIdStr());
        precess4.setDeployRecordId(recordId);
        precess4.setCreateTime(System.currentTimeMillis());
        precess4.setStatus(0);
        precess4.setStage(4);
        precess4.setName("MOM管控中心");

        DeployPrecessEntity precess5 = new DeployPrecessEntity();
        precess5.setId(IdUtil.getSnowflakeNextIdStr());
        precess5.setDeployRecordId(recordId);
        precess5.setCreateTime(System.currentTimeMillis());
        precess5.setStatus(0);
        precess5.setStage(5);
        precess5.setName("MOM节点管理器");

        deployProcessService.save(List.of(precess1, precess2, precess3, precess4, precess5));
        return precess1;
    }


}
