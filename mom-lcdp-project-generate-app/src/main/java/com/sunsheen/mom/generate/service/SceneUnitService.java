package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.SceneUnitSaveDto;

public interface SceneUnitService {

    Restful create(AddDto addDto);

    Restful delete(String projectName, String code);

    Restful save(SceneUnitSaveDto sceneUnitSaveDto);

    Restful get(String projectName, String code);

    Restful getRef(String projectName, String code);
}
