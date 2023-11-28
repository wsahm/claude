package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageFlowSaveDto;

public interface PageFlowService {

    Restful get(String projectName, String code);

    Restful create(AddDto addDto);

    Restful save(PageFlowSaveDto pageFlowSaveDto);

    Restful delete(String projectName, String code);
}
