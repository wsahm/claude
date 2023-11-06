package com.sunsheen.mom.generate.service.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.service.ServiceSaveDto;

public interface ServiceService {

    Restful getAll(String projectName, String sceneId);

    Restful create(ServiceSaveDto serviceSaveDto);

    Restful update(ServiceSaveDto serviceSaveDto);

    Restful getDasService(String projectName);
}
