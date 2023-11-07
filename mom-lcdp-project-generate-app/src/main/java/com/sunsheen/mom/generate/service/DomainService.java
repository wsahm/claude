package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.DomainCreateDto;

/**
 * 域服务接口
 */
public interface DomainService {
    Restful create(DomainCreateDto dto);

    Restful get(String projectName);
}
