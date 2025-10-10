package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.dto.Node;

import java.util.List;

public interface NavigationService {
    List<Node> getNavigation(String id, String taskId, String projectId);

    /**
     * 获取业务场景树
     * @param projectId
     * @return
     */
    List<Node> getSceneTree(String projectId);

    /**
     * 获取页面设计树
     * @param projectId
     * @return
     */
    List<Node> getPgTree(String projectId);

}
