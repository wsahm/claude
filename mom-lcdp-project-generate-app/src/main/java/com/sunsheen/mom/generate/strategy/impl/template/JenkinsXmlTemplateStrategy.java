package com.sunsheen.mom.generate.strategy.impl.template;

import cn.hutool.core.net.NetUtil;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.stereotype.Service;

/**
 * Jenkins.xml模板文件处理
 */
@Service(ProjectConstants.JENKINS_XML)
public class JenkinsXmlTemplateStrategy implements TemplateStrategy {

    private final ServerProperties serverProperties;

    private final JenkinsProperties jenkinsProperties;

    public JenkinsXmlTemplateStrategy(JenkinsProperties jenkinsProperties, ServerProperties serverProperties) {
        this.jenkinsProperties = jenkinsProperties;
        this.serverProperties = serverProperties;
    }

    @Override
    public String replace(String content, BaseMetadata projectCreateDto, String... params) {
        String projectManagerUrl = NetUtil.getLocalhostStr() + ":" + serverProperties.getPort()
                + "/" + serverProperties.getServlet().getContextPath();
        String appTypeId = jenkinsProperties.getParams().getAppTypeId();
        String appTypeName = jenkinsProperties.getParams().getAppTypeName();
        String registryUrl = jenkinsProperties.getParams().getRegistryUrl();
        String managerAppId = jenkinsProperties.getParams().getManagerAppId();
        content = content.replace("${project_description}", projectCreateDto.getDescription())
                .replace("${project_name}", projectCreateDto.getProjectName())
                .replace("${default_registry_url}", registryUrl)
                .replace("${git_repository_url}", params[0])
                .replace("${project-manager-url}", projectManagerUrl)
                .replace("${project_type_id}", appTypeId)
                .replace("${project_type_name}", appTypeName)
                .replace("${default_manager_appid}", managerAppId);
        return content;
    }
}
