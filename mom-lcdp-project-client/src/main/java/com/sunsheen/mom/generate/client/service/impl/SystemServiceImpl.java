package com.sunsheen.mom.generate.client.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.client.pojo.vo.SystemInfoVo;
import com.sunsheen.mom.generate.client.properties.ProjectProperties;
import com.sunsheen.mom.generate.client.service.SystemService;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.stereotype.Service;

@Service
public class SystemServiceImpl implements SystemService {

    public final ServerProperties serverProperties;

    public final ProjectProperties projectProperties;

    public SystemServiceImpl(ProjectProperties projectProperties, ServerProperties serverProperties) {
        this.projectProperties = projectProperties;
        this.serverProperties = serverProperties;
    }

    @Override
    public Restful getInfo() {
        String serviceUrl = projectProperties.getService().getUrl();
        String gatewayUrl = projectProperties.getGateway().getUrl();
        String iamUrl = projectProperties.getIam().getUrl();
        String contextPath = projectProperties.getService().getContextPath();
        SystemInfoVo systemInfoVo = new SystemInfoVo();
        systemInfoVo.setServiceUrl(serviceUrl);
        systemInfoVo.setGatewayUrl(gatewayUrl);
        systemInfoVo.setIamUrl(iamUrl);
        systemInfoVo.setContextPath(contextPath);
        return Restful.builder().data(systemInfoVo).msg("获取系统配置信息成功!").build();
    }

}
