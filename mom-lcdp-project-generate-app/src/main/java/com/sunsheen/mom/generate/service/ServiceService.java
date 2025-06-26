package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.DasServiceProviderDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.ServiceDto;

import java.util.List;

public interface ServiceService {

    Restful getAll(String projectName, String parentCode);

    Restful create(ServiceDto serviceSaveDto);

    Restful update(ServiceDto serviceSaveDto);

    Restful<List<DasServiceProviderDto>> getDasService(String projectName);

    Restful findReference(String projectName, String code);

    Restful delete(String projectName, String code, List<String> reference);
}
