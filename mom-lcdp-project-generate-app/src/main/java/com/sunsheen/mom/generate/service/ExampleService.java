package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;

public interface ExampleService {

    Restful getExampleAndView(String ip, String viewType, String nodeCode);

    Restful createExample(String ip);

    Restful reset(String ip);

    Restful clearAll();

    Restful getPage(String ip, String code);

    Restful getPageFlow(String ip, String code);
}
