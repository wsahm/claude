package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.stereotype.Service;

public interface SceneService {
    Restful getscennDescription(String id);

    Restful getSceneUnitList(String sceneId);

    Restful getSceneUnitDetail(String sceneUnitId);
}
