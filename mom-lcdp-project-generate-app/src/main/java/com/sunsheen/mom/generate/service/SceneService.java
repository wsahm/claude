package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneSaveDto;

public interface SceneService {

    Restful create(AddDto sceneDto);

    Restful save(SceneSaveDto sceneSaveDto);

    Restful delete(String projectName, String code);

    Restful get(String projectName, String code);

    Restful getAll(String projectName);
}
