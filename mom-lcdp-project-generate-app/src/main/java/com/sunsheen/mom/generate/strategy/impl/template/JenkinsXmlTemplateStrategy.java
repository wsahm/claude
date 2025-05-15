package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

/**
 * Jenkins.xml模板文件处理
 */
@Service(ProjectConstants.JENKINS_XML)
public class JenkinsXmlTemplateStrategy implements TemplateStrategy {

    private final ServerProperties serverProperties;

    private final JenkinsProperties jenkinsProperties;

    public JenkinsXmlTemplateStrategy(@Nullable JenkinsProperties jenkinsProperties,
                                      ServerProperties serverProperties) {
        this.jenkinsProperties = jenkinsProperties;
        this.serverProperties = serverProperties;
    }

    @Override
    public String replace(String content, BaseMetadata projectCreateDto, String... params) {
        String appTypeId = jenkinsProperties.getParams().getAppTypeId();
        String jdk = jenkinsProperties.getParams().getJdk();
        String gitCredentialsId = jenkinsProperties.getParams().getGitCredentialsId();
        String appTypeName = jenkinsProperties.getParams().getAppTypeName();
        String registryUrl = jenkinsProperties.getParams().getRegistryUrl();
        content = content.replace("${project_description}", projectCreateDto.getDescription())
                .replace("${project_name}", projectCreateDto.getProjectName())
                .replace("${default_registry_url}", registryUrl)
                .replace("${jdk_version}", jdk)
                .replace("${git_repository_url}", params[0])
                .replace("${project_type_id}", appTypeId)
                .replace("${git_credentials_id}", gitCredentialsId)
                .replace("${deploy_nodes}", params[1])
                .replace("${project_type_name}", appTypeName);
        return content;
    }
}
