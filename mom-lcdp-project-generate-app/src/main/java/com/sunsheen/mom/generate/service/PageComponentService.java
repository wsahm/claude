package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;

public interface PageComponentService {

    Restful upload(PageComponentDto pageComponentDto);

    Restful find();

    Restful download(String projectName, String pageCode, String pageComponentCode);
}
