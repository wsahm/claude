package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.stereotype.Service;

public interface SceneService {
    Restful getscennDescription(Long id);

    Restful getSceneUnitList(Long sceneId);

    Restful getSceneUnitDetail(Long sceneUnitId);
}
