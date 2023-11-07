package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;

public interface PageService {
    
    Restful get(String projectName, String code);

    Restful create(AddDto addDto);

    Restful save(AddDto addDto);

    Restful delete(String projectName, String code);
}
