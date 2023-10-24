package com.sunsheen.mom.generate.service.object;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.object.data.DataCreateDto;

public interface DataService {

    Restful getAll(String projectName, String parentId);

    Restful create(DataCreateDto dataCreateDto);

    Restful update(DataCreateDto dataCreateDto);
}
