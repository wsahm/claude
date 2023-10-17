package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.unit.SceneUnitSaveDto;

public interface SceneUnitService {
    
    Restful create(SceneUnitCreateDto sceneUnitCreateDto);

    Restful delete(String projectName, String fullPath);

    Restful save(SceneUnitSaveDto sceneUnitSaveDto);

    Restful get(String projectName, String fullPath);
}
