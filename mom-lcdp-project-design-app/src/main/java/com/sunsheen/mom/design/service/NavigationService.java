package com.sunsheen.mom.design.service;

import com.sunsheen.mom.design.pojo.dto.Node;

import java.util.List;

public interface NavigationService {
    List<Node> getNavigation(String id, String taskId, String projectId);
}
