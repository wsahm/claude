package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.PageComponentDto;

import java.util.Map;

public interface PageComponentService {

    Restful upload(PageComponentDto pageComponentDto);

    Restful find();

    Restful download(String projectName, String pageCode, String id, Map<String, Object> replaceParams);
}
