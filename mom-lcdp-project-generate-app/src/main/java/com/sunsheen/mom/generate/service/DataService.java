package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.object.data.DataSaveDto;

public interface DataService {

    Restful getAll(String projectName, String parentCode);

    Restful create(DataSaveDto dataSaveDto);

    Restful update(DataSaveDto dataSaveDto);
}
