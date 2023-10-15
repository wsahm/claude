package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.scene.SceneCreateDto;
import com.sunsheen.mom.generate.pojo.dto.scene.SceneSaveDto;

public interface SceneService {

    Restful create(SceneCreateDto sceneDto);

    Restful save(SceneSaveDto sceneSaveDto);

    Restful delete(String projectName, String fullPath);

    Restful get(String projectName, String fullPath);

    Restful getAll(String projectName);
}
