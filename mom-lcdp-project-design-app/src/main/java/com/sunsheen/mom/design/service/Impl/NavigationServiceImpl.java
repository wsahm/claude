package com.sunsheen.mom.design.service.Impl;

import com.sunsheen.mom.design.constants.NavigationConstants;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.pojo.entity.Navigation;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.repository.NavigationRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.service.NavigationService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NavigationServiceImpl implements NavigationService {
    @Resource
    NavigationRepository navigationRepository;
    @Resource
    private SceneRepository sceneRepository;

    @Override
    public List<Node> getNavigation(Long id) {
        Navigation navigation = navigationRepository.findById(id).orElseThrow(()->new RuntimeException("未找到导航数据"));
        List<Node> content = navigation.getContent();
        // 递归遍历节点，添加业务场景Id
        traverseAndModifyNodes(content);
        return content;
    }

    private void traverseAndModifyNodes(List<Node> nodes) {
        if (nodes == null) return;
        for (Node node : nodes) {
            if (NavigationConstants.FACTORY_SCENE.equals(node.getCode())) {
                // 插入场景Id
                modifyTargetChildren(node.getChildren());
            }
            // 递归
            traverseAndModifyNodes(node.getChildren());
        }
    }

    private void modifyTargetChildren(List<Node> children) {
        if (children == null) return;
        List<Scene> sceneList = sceneRepository.findAll();
        for (Scene scene : sceneList){
            String sceneName = scene.getName();
            for (Node child : children) {
                // 匹配
                if (sceneName.equals(child.getName())) {
                    child.setId(scene.getId());
                }
            }
        }
    }
}
