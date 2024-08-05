package com.sunsheen.mom.generate.strategy.impl.template;

import cn.hutool.core.net.NetUtil;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.core.env.Environment;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

/**
 * Jenkins.xml模板文件处理
 */
@Service(ProjectConstants.JENKINS_COMPONENT_XML)
public class JenkinsComponentXmlTemplateStrategy implements TemplateStrategy {

    private final GlobalProperties globalProperties;

    private final JenkinsProperties jenkinsProperties;

    private final Environment environment;

    public JenkinsComponentXmlTemplateStrategy(GlobalProperties globalProperties,
                                            @Nullable JenkinsProperties jenkinsProperties,
                                            Environment environment) {
        this.globalProperties = globalProperties;
        this.jenkinsProperties = jenkinsProperties;
        this.environment = environment;
    }

    @Override
    public String replace(String content, BaseMetadata projectCreateDto, String... params) {
        String restPort = environment.getProperty("local.server.port");
        String restfulPrefix = environment.getProperty("server.servlet.context-path");
        String projectUrl = "http://" + NetUtil.getLocalhostStr() + ":" + restPort + restfulPrefix;
        content = content.replace("${project_description}", projectCreateDto.getDescription())
                .replace("${default_mom_web_url}", projectUrl)
                .replace("${project_name}", projectCreateDto.getProjectName())
                .replace("${git_repository_url}", params[0])
                .replace("${default_repository_url}", jenkinsProperties.getParams().getMavenRepositoryUrl())
                .replace("${default_repository_server_id}", jenkinsProperties.getParams().getMavenRepositoryId());
        return content;
    }
}
