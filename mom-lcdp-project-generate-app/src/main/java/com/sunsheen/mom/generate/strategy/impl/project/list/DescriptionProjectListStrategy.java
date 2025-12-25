package com.sunsheen.mom.generate.strategy.impl.project.list;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DomainService;
import com.sunsheen.mom.generate.strategy.ProjectListStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.system.service.PermissionTypeService;
import com.sunsheen.mom.system.service.SystemPermissionService;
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
    private final PermissionTypeService permissionTypeService;
    private final SystemPermissionService systemPermissionService;
    private final DomainService domainService;


    private DescriptionProjectListStrategy(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath,
                                           GlobalProperties globalProperties, PermissionTypeService permissionTypeService, SystemPermissionService systemPermissionService, DomainService domainService) {
        this.rootPath = rootPath;
        this.globalProperties = globalProperties;
        this.permissionTypeService = permissionTypeService;
        this.systemPermissionService = systemPermissionService;
        this.domainService = domainService;
    }

    @Override
    public Restful<List<ProjectListVo>> list(PageProjectDto pageProjectDto) {
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        List<String> parents = pageProjectDto.getParent();
        String paramName = pageProjectDto.getProjectName();
        String creator = pageProjectDto.getCreator();
        JWTPayload jwtPayload = JWTUtil.getJwtPayload();
        // 获取当前用户的权限
        List<String> iamUrls = projects.stream().map(item -> {
            return StrUtil.isBlank(item.getIamUrl()) ? globalProperties.getIam().getUrl() : item.getIamUrl();
        }).distinct().toList();
        Map<String, Map<String, String>> iamUrlMap = new HashMap<>();
        for (String iamUrl : iamUrls) {
            URI uri = URI.create(iamUrl);
            Restful<List<String>> response = systemPermissionService.codesByAccountAndType(jwtPayload.getAccount(), globalProperties.getIam().getProjectPermissionTypeCode());
            if (Objects.isNull(response) || !response.isSuccess()) {
                throw new DasException("从 [" + iamUrl + "] 获取用户权限失败，请检查IAM系统");
            }
            Map<String, String> map = response.getData().stream().collect(Collectors.toMap(item -> {
                return item.split(":")[0];
            }, Function.identity(), (first, second) -> first));
            iamUrlMap.put(iamUrl, map);
        }
        // 筛选
        List<ProjectListVo> result = new ArrayList<>();
        for (BaseProjectMetadata projectBaseSource : projects) {
            String projectAsName = projectBaseSource.getProjectAsName();
            String parent = projectBaseSource.getParent();
            String projectCreator = projectBaseSource.getCreator();
            String projectName = projectBaseSource.getProjectName();
            if ((StrUtil.isEmpty(paramName) || projectAsName.contains(paramName)) &&
                    (CollUtil.isEmpty(parents) || parents.contains(parent)) &&
                    (StrUtil.isEmpty(creator) || StrUtil.isEmpty(projectCreator) || creator.equals(projectCreator))) {
                ProjectListVo projectListVo = BeanUtil.copyProperties(projectBaseSource, ProjectListVo.class);

                // 如果有项目集条件，先按所属项目集过滤
                String workPath = PathFactory.getProjectWorkPath(rootPath, projectName);
                String frontName = StringFactory.getProjectFrontName(projectName);
                if (pageProjectDto.getEnterpriseProjectSetId() != null && !pageProjectDto.getEnterpriseProjectSetId().isEmpty()){
                    BaseProjectMetadata baseProjectMetadata = ProjectUtil.readDotProject(workPath, ""); // workPath 已包含工程名
                    if (!pageProjectDto.getEnterpriseProjectSetId().equals(baseProjectMetadata.getEnterpriseProjectSetId())){
                        continue;
                    }
                }

                // 统计场景数量
                int cjCnt = OmlUtil.findReferencesStartsWith(workPath, frontName, Constants.SCENE_CODE_PREFIX_CJ).size();
                // 统计场景单元数量
                int dyCnt = OmlUtil.findReferencesStartsWith(workPath, frontName, Constants.SCENE_UNIT_CODE_PREFIX_DY).size();
                projectListVo.setCjCnt(cjCnt);
                projectListVo.setDyCnt(dyCnt);

                // 获取一级域名称简称
                List<OmlMetadata.Reference> referencesStartsWith = OmlUtil.findReferencesStartsWith(workPath, StringFactory.getProjectFrontName(projectName), Constants.DOMAIN_CODE_PREFIX_YW);
                List<String> filteredDomainNames = referencesStartsWith.stream()
                        .filter(ref -> ref.getName() != null && !ref.getName().equals(Constants.DOMAIN_NAME_EXCLUDE))
                        .map(ref -> ref.getName().replace(Constants.DOMAIN_NAME_SUFFIX_1,"").replace(Constants.DOMAIN_NAME_SUFFIX_2,"").replace(Constants.DOMAIN_NAME_SUFFIX_3,""))
                        .toList();
                Set<String> domains = new HashSet<>(filteredDomainNames);
                projectListVo.setDomainList(domainService.getProjectSceneSubDomainParentDomain(projectName));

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
                if (globalProperties.getIam().getEnable()
                        && (Objects.isNull(map) || !map.containsKey(projectListVo.getProjectName()))) {
                    continue;
                }
                result.add(projectListVo);
            }
        }
        ProjectUtil.sort(result, pageProjectDto.getOrder(), pageProjectDto.getSort());
        if (pageProjectDto.getLimit() == null){
            return Restful.<List<ProjectListVo>>builder().count(result.size()).data(result).msg("查询工程").build();
        }
        // 分页
        int page = Math.max((pageProjectDto.getPage() - 1), 0);
        List<ProjectListVo> pageItems = CollUtil.page(page, pageProjectDto.getLimit(), result);
        return Restful.<List<ProjectListVo>>builder().count(result.size()).data(pageItems).msg("查询工程").build();
    }
}
