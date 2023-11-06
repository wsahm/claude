package com.sunsheen.mom.generate.service.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataSaveDto;

public interface DataService {

    Restful getAll(String projectName, String code);

    Restful create(DataSaveDto dataSaveDto);

    Restful update(DataSaveDto dataSaveDto);
}
