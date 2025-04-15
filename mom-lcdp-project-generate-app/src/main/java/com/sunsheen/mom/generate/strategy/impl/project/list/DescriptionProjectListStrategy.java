package com.sunsheen.mom.generate.strategy.impl.project.list;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.ProjectListStrategy;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service("description")
public class DescriptionProjectListStrategy implements ProjectListStrategy<ProjectListVo> {

    private final String rootPath;

    private final GlobalProperties globalProperties;


    private DescriptionProjectListStrategy(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath, GlobalProperties globalProperties) {
        this.rootPath = rootPath;
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful<List<ProjectListVo>> list(PageProjectDto pageProjectDto) {
        List<BaseProjectMetadata> projects = ProjectUtil.getWorkspaceProject(rootPath);
        List<String> parents = pageProjectDto.getParent();
        String paramName = pageProjectDto.getProjectName();
        String creator = pageProjectDto.getCreator();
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
