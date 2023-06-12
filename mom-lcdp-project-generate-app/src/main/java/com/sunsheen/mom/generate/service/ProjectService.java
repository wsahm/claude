package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectDto;

public interface ProjectService {
    Restful create(String projectName);

    Restful operate(ProjectDto projectDto);

    Restful reactFileList(String projectName, String projectType);

    Restful readFile(String projectName, String fullName);

    Restful build(String projectName, String projectType);

    Restful mvnPackage(String projectName, String projectType);

    Restful packageDown(String projectName);

    Restful clear(String projectName, String projectType);

}
