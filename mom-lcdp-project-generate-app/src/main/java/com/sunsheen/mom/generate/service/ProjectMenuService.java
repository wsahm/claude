package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenuDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectMenusSaveDto;
import com.sunsheen.mom.generate.pojo.vo.ProjectPublishMenuVo;

import java.util.List;

public interface ProjectMenuService {

    Restful<?> findMenu(String typeName);

    Restful<String> saveMenu(ProjectMenusSaveDto projectMenusSaveDto);

    Restful<?> getNavigation(String projectName);
}
