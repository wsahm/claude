package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageSaveDto;

public interface PageService {

    Restful get(String projectName, String code);
    
    Restful getSystem(String projectName, String code);
    
    Restful saveSystem(PageSaveDto pageSaveDto);

    Restful create(AddDto addDto);

    Restful save(PageSaveDto pageSaveDto);

    Restful delete(String projectName, String code);

    Restful pageComponent(PageComponentDto pageComponentDto);
}
