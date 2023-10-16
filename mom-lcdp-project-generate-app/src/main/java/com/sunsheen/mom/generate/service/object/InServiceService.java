package com.sunsheen.mom.generate.service.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceCreateDto;

public interface InServiceService {

    Restful getAll(String projectName, String fullPath);

    Restful create(InServiceCreateDto inServiceCreateDto);

    Restful update(InServiceCreateDto inServiceCreateDto);

    Restful getDasService(String projectName);
}
