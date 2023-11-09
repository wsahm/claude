package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.OmlService;
import com.sunsheen.mom.generate.utils.OmlUtil;
import org.springframework.stereotype.Service;

@Service
public class OmlServiceImpl implements OmlService {

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public OmlServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public Restful belong(String projectName, String code) {
        String belong = OmlUtil.findBelong(rootPath, projectName, code);
        return Restful.builder().msg("获取父级物质编码成功").data(belong).build();
    }

}
