package com.sunsheen.mom.generate.service.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceCreateDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceCreateDto;

public interface OutServiceService {

    Restful getAll(String projectName, String fullPath);

    Restful create(OutServiceCreateDto outServiceCreateDto);

    Restful update(OutServiceCreateDto outServiceCreateDto);
}
