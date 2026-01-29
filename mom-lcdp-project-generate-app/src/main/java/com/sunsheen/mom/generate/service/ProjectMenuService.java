package com.sunsheen.mom.generate.service;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenuDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenusSaveDto;

public interface ProjectMenuService {

    Entity findMenu(String typeName);

    Entity saveMenu(ProjectMenusSaveDto projectMenusSaveDto);
}
