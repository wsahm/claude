package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.generate.pojo.dto.PageConditionDto;
import com.sunsheen.mom.generate.pojo.dto.PageObjectLibDto;

public interface BaseSourceService {

    Restful treeFromDomain();

    Restful findObject(ResourceLimitDto resourceLimitDto);

    Restful dataObject(ResourceLimitDto resourceLimitDto);

    Restful service(ResourceLimitDto resourceLimitDto);
    

    Restful role(ResourceLimitDto resourceLimitDto);

    Restful maven(MavenDto mavenDto);

    Restful getMaven();

    Restful treeFromScene();

    Restful pageFlowList();
}
