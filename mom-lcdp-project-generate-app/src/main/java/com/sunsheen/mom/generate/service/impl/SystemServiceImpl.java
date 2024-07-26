package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.vo.SystemDefaultInfoVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SystemService;
import org.springframework.stereotype.Service;

@Service
public class SystemServiceImpl implements SystemService {

    private final GlobalProperties globalProperties;

    public SystemServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful getDefaultInfo() {
        SystemDefaultInfoVo systemDefaultInfoVo = new SystemDefaultInfoVo();
        systemDefaultInfoVo.setServiceUrl(globalProperties.getGateway().getUrl());
        systemDefaultInfoVo.setGatewayUrl(globalProperties.getGateway().getUrl());
        systemDefaultInfoVo.setIamUrl(globalProperties.getIam().getUrl());
        return Restful.builder().data(systemDefaultInfoVo).msg("获取系统配置信息成功!").build();
    }
}
