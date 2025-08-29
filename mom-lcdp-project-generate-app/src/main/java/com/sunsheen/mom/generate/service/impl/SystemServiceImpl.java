package com.sunsheen.mom.generate.service.impl;

import java.net.URI;

import com.sunsheen.mom.system.service.SystemNavigationService;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.vo.SystemDefaultInfoVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SystemService;

@Service
public class SystemServiceImpl implements SystemService {

    private final GlobalProperties globalProperties;
    private final SystemNavigationService systemNavigationService;
    

    public SystemServiceImpl(GlobalProperties globalProperties, SystemNavigationService systemNavigationService) {
        this.globalProperties = globalProperties;
        this.systemNavigationService = systemNavigationService;
    }

    @Override
    public Restful getDefaultInfo() {
        SystemDefaultInfoVo systemDefaultInfoVo = new SystemDefaultInfoVo();
        systemDefaultInfoVo.setServiceUrl(globalProperties.getGateway().getUrl());
        systemDefaultInfoVo.setGatewayUrl(globalProperties.getGateway().getUrl());
        systemDefaultInfoVo.setIamUrl(globalProperties.getIam().getUrl());
        return Restful.builder().data(systemDefaultInfoVo).msg("获取系统配置信息成功!").build();
    }

	@Override
	public Restful<?> navigation(String account) {
		String iamUrl = globalProperties.getIam().getUrl();
		URI uri = URI.create(iamUrl);
        return systemNavigationService.list("mom-navagation-menu", account);
	}
    
    
}
