package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;

public interface ExampleService {

    Restful getExample(String ip, String folderName);

    Restful createExample(String ip, String folderName);

    Restful readFile(String ip, String fullName);

    Restful save(String ip, ProjectOperateDto projectOperateDto);

    Restful reset(String remoteAddr, String fullPath);

    Restful clearAll();
}
