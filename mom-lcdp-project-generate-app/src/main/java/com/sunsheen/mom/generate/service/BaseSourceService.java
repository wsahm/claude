package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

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

	Restful<?> pageFlowComponent();

    Resource pageFlowBaseJs();
}
