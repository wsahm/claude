package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSceneDto;

public interface TaskService {

    <T extends BaseSceneDto> Restful addTask(String projectPath, T s);
}
