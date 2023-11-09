package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceSaveDto;

public interface ServiceService {

    Restful getAll(String projectName, String parentCode);

    Restful create(ServiceSaveDto serviceSaveDto);

    Restful update(ServiceSaveDto serviceSaveDto);

    Restful getDasService(String projectName);
}
