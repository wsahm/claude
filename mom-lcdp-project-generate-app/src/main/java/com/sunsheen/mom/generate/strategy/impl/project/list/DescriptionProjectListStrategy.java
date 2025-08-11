package com.sunsheen.mom.generate.strategy.impl.project.list;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.iam.IamTypeDto;
import com.sunsheen.mom.generate.pojo.dto.iam.PermissionsDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ProjectListStrategy;
import com.sunsheen.mom.generate.utils.IamUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("description")
public class DescriptionProjectListStrategy implements ProjectListStrategy<ProjectListVo> {

    private final String rootPath;

    private final GlobalProperties globalProperties;
    private final IamApi iamApi;


    private DescriptionProjectListStrategy(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath, GlobalProperties globalProperties, IamApi iamApi) {
        this.rootPath = rootPath;
        this.globalProperties = globalProperties;
        this.iamApi = iamApi;
    }

    @Override
    public Restful<List<ProjectListVo>> list(PageProjectDto pageProjectDto) {
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        List<String> parents = pageProjectDto.getParent();
        String paramName = pageProjectDto.getProjectName();
        String creator = pageProjectDto.getCreator();
        // 获取当前用户的权限
        List<String> iamUrls = projects.stream().map(item -> {
            return StrUtil.isBlank(item.getIamUrl()) ? globalProperties.getIam().getUrl() : item.getIamUrl();
        }).distinct().toList();
        Map<String, Map<String, String>> iamUrlMap = new HashMap<>();
        for (String iamUrl : iamUrls) {
            URI uri = URI.create(iamUrl);
            DasResponse<IamTypeDto> iamTypeResponse = iamApi.findTypeByCode(uri, globalProperties.getIam().getProjectPermissionTypeCode()).getBody();
            if (Objects.isNull(iamTypeResponse) || !iamTypeResponse.getCode().equals(0)) {
                throw new DasException("配置项目权限管理的权限类型 [" + globalProperties.getIam().getProjectPermissionTypeCode() + "] 不存在");
            }
            IamTypeDto iamTypeDto = iamTypeResponse.getData();
            DasResponse<List<PermissionsDto>> response = iamApi.findPermissionByType(uri, iamTypeDto.getId()).getBody();
            if (Objects.isNull(response) || !response.getCode().equals(0)) {
                throw new DasException("从 [" + iamUrl + "] 获取用户权限失败，请检查IAM系统");
            }
            Map<String, String> map = response.getData().stream().collect(Collectors.toMap(PermissionsDto::getCode, PermissionsDto::getName));
            iamUrlMap.put(iamUrl, map);
        }
        // 筛选
        List<ProjectListVo> result = new ArrayList<>();
        for (BaseProjectMetadata projectBaseSource : projects) {
            String projectAsName = projectBaseSource.getProjectAsName();
            String parent = projectBaseSource.getParent();
            String projectCreator = projectBaseSource.getCreator();
            if ((StrUtil.isEmpty(paramName) || projectAsName.contains(paramName)) &&
                    (CollUtil.isEmpty(parents) || parents.contains(parent)) &&
                    (StrUtil.isEmpty(creator) || StrUtil.isEmpty(projectCreator) || creator.equals(projectCreator))) {
                ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);
                if (StrUtil.isEmpty(projectListVo.getGatewayUrl())) {
                    projectListVo.setGatewayUrl(globalProperties.getGateway().getUrl());
                }
                if (StrUtil.isEmpty(projectListVo.getIamUrl())) {
                    projectListVo.setIamUrl(globalProperties.getIam().getUrl());
                }
                if (StrUtil.isEmpty(projectListVo.getServiceUrl())) {
                    projectListVo.setServiceUrl(globalProperties.getGateway().getUrl());
                }
                Map<String, String> map = iamUrlMap.get(projectListVo.getIamUrl());
                if (Objects.isNull(map) || !map.containsKey(projectListVo.getProjectName())) {
                    continue;
                }
                result.add(projectListVo);
            }
        }
        ProjectUtil.sort(result, pageProjectDto.getOrder(), pageProjectDto.getSort());
        // 分页
        int page = Math.max((pageProjectDto.getPage() - 1), 0);
        List<ProjectListVo> pageItems = CollUtil.page(page, pageProjectDto.getLimit(), result);
        return Restful.<List<ProjectListVo>>builder().count(result.size()).data(pageItems).msg("查询工程").build();
    }
}
