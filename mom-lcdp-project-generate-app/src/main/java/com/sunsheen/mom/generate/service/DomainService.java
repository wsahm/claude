package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.DomainCreateDto;

import java.io.IOException;

/**
 * 域服务接口
 */
public interface DomainService {
    Restful create(DomainCreateDto dto);

    Restful get(String projectName);

    Restful<String> findBelongDomain(String projectName, String code);

    Restful<String> findBelongSubDomain(String projectName, String code);

    Restful tree(String projectName) throws IOException;
}
