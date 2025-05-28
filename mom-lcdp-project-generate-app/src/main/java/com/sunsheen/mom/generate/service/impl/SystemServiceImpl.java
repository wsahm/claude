package com.sunsheen.mom.generate.service.impl;

import java.net.URI;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.IamApi;
import com.sunsheen.mom.generate.pojo.vo.SystemDefaultInfoVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.SystemService;

@Service
public class SystemServiceImpl implements SystemService {

    private final GlobalProperties globalProperties;
    
    private final IamApi iamApi;

    public SystemServiceImpl(GlobalProperties globalProperties, IamApi iamApi) {
        this.globalProperties = globalProperties;
        this.iamApi = iamApi;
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
		Object data = iamApi.findNavigation(uri, "mom-navagation-menu", account).getBody();
		return Restful.builder().data(data).build();
	}
    
    
}
