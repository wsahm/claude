/**
 *
 */
package com.sunsheen.mom.generate.service.impl.vcs;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.generate.pojo.dto.das.EntityDto;
import com.sunsheen.mom.generate.pojo.dto.das.ResultDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.AppDeployPackageDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.ManagerNodeCreateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsTagService;
import com.sunsheen.mom.version.common.constants.CodeConstants;
import com.sunsheen.mom.version.common.pojo.ProjectReleaseDto;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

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


    public VcsTagServiceImpl(@Nullable RepositoryTagService repositoryTagService, @Nullable RepositoryBranchService repositoryBranchService,
                             RegistryApi registryApi, GlobalProperties globalProperties, @Nullable JenkinsProperties jenkinsProperties) {
        this.repositoryTagService = repositoryTagService;
        this.repositoryBranchService = repositoryBranchService;
        this.registryApi = registryApi;
        this.globalProperties = globalProperties;
        this.jenkinsProperties = jenkinsProperties;

    }

    @Override
    public Restful getTagList(String projectName) {
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

        return repositoryTagService.getReleaseList(projectPath, projectName);
    }

    @Override
    public Restful add(String projectName, ProjectReleaseDto projectReleaseDto) {
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
        String branchName = projectReleaseDto.getBranchName();
        String commitId = projectReleaseDto.getCommitId();
        // 提交信息  提交账号  提交时间戳
        String fullMessage = projectReleaseDto.getAuthor().getAccount() + CodeConstants.SEPERATOR
                + projectReleaseDto.getDescription() + CodeConstants.SEPERATOR + Instant.now().toEpochMilli();
        // 分支名为空
        if (CharSequenceUtil.isEmpty(branchName)) {
            return repositoryTagService.createRelease(projectPath, projectName, projectReleaseDto.getTagName(), "",
                    fullMessage);
        }
        // 提交id为空，获取所在分支最新id
        if (CharSequenceUtil.isEmpty(commitId)) {
            Restful<String> restful = repositoryBranchService.getBranchCommitId(projectPath, projectName, branchName);
            if (restful.getCode() == Restful.CODE_ERROR) {
                return restful;
            }
            commitId = restful.getData();
        }

        return repositoryTagService.createRelease(projectPath, projectName, projectReleaseDto.getTagName(), commitId,
                fullMessage);
    }

    @Override
    public Restful delete(String projectName, String tagName) {
        String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();

        return repositoryTagService.deleteRelease(projectPath, projectName, tagName);
    }

    @Override
    public Restful getManagerNodes(String token, String refreshToken) {
        ResultDto data = registryApi.getManageNodes(token, refreshToken).getBody();

        return Restful.builder().data(data.getData()).count(data.getCount()).build();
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

    @Override
    public Restful deploy(String appId, String tagId) {
        // 根据tagId获取文件包，先导出
        // 实际是与jerkins对接

        return Restful.builder().data("").build();
    }

    @Override
    public Restful getDeployPackage(String projectName) {
        String typeId = jenkinsProperties.getParams().getAppTypeId();
        ResultDto result = registryApi.getMomApp(1, 1000, projectName, typeId).getBody();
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
    public Restful deleteDeployPackage(String appId) {
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        formData.add("id", appId);
        String msg = registryApi.deleteDeployPackage(formData).getBody();
        return Restful.builder().data(msg).build();
    }

    @Override
    public Restful deploy(String appId, String id, String fileName) {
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


}
