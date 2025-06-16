package com.sunsheen.mom.generate.service.system.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.service.system.NavigationService;
import com.sunsheen.mom.system.service.SystemNavigationService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class NavigationServiceImpl implements NavigationService {
    @Resource
    private SystemNavigationService systemNavigationService;
    @Override
    public Restful<?> list() {
        String token = TokenUtil.getToken();
        return systemNavigationService.list("", token);
    }
}
