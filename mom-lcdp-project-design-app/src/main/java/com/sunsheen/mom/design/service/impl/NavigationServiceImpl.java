package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.constants.NavigationConstants;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.pojo.entity.Navigation;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.enums.BusinessConstant;
import com.sunsheen.mom.design.repository.NavigationRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.service.NavigationService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    /**
     * 递归方法
     * @param nodes 节点
     */
    private void traverseAndModifyNodes(List<Node> nodes) {
        if (nodes == null) return;
        for (Node node : nodes) {
            // 业务逻辑
            if (NavigationConstants.FACTORY_SCENE.equals(node.getCode())) {
                // 插入业务场景
                insertSceneNodes(node);
            }
            // 递归
            traverseAndModifyNodes(node.getChildren());
        }
    }

    /**
     * 插入场景Node
     * @param node 节点
     */
    private void insertSceneNodes(Node node){
        List<Node> sceneNodes = new ArrayList<>();
        List<Scene> all = sceneRepository.findAll();
        all.forEach(scene->{
            Node node1 = new Node();
            node1.setId(scene.getId());
            node1.setName(scene.getName());
            node1.setCode(NavigationConstants.BUSINESS_SCENE+"."+scene.getName());
            // 设置场景的固定目录
            node1.setChildren(getSceneFixedDirectory());
            sceneNodes.add(node1);
        });
        node.setChildren(sceneNodes);
    }

    private List<Node> getSceneFixedDirectory() {
        List<Node> fixedNodes = new ArrayList<>();
        for (BusinessConstant constant : BusinessConstant.values()){
            Node node = new Node();
            node.setCode(constant.getCode());
            node.setName(constant.getName());
            fixedNodes.add(node);
        }
        return fixedNodes;
    }

}
