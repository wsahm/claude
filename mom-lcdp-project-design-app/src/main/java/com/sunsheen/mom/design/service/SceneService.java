package com.sunsheen.mom.design.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.pojo.entity.Scene;
import org.springframework.stereotype.Service;

import java.util.List;

public interface SceneService {
    Restful getscennDescription(String id);

    Restful getSceneUnitList(String sceneId);

    Restful getSceneUnitDetail(String sceneUnitId);

    List<Scene> getSceneListByProjectId(Integer projectId);

    List<Node> getSceneTree(Integer projectId);
}
