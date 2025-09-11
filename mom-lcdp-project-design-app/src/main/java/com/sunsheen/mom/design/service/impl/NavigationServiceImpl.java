package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.constants.NavigationConstants;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.pojo.entity.Navigation;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import com.sunsheen.mom.design.pojo.enums.BusinessConstant;
import com.sunsheen.mom.design.repository.NavigationRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.UseCaseDiagramRepository;
import com.sunsheen.mom.design.service.NavigationService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class NavigationServiceImpl implements NavigationService {
    @Resource
    NavigationRepository navigationRepository;
    @Resource
    private SceneRepository sceneRepository;
    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;

    @Override
    public List<Node> getNavigation(String id) {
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
            // 如果节点code为业务场景
            if (NavigationConstants.FACTORY_SCENE.equals(node.getCode())) {
                // 插入业务场景
                insertSceneNodes(node);
                return;
            }
            // 递归下一层
            traverseAndModifyNodes(node.getChildren());
        }
    }

    /**
     * 插入业务场景、设置固定目录、并在固定目录下插入各类列表
     * @param node 节点
     */
    private void insertSceneNodes(Node node){
        List<Node> sceneNodes = new ArrayList<>();
        List<Scene> all = sceneRepository.findAll();
        all.forEach(scene->{
            Node node1 = new Node();
            node1.setId(scene.getId());
            node1.setName(scene.getName());
            node1.setCode(NavigationConstants.BUSINESS_SCENE+"."+scene.getId());
            // 设置场景的目录
            List<Node> scenedDirectory = getSceneFixedDirectory();
            scenedDirectory.forEach(dr->{
                //如果节点code为用例分析,插入用例图列表
                if (BusinessConstant.USE_CASE_ANALYSIS.getCode().equals(dr.getCode().substring(0,5))){
                    insertUseCaseDiagram(dr,scene.getId());
                }
                if(BusinessConstant.PROCESS.getCode().equals(dr.getCode().substring(0,5))){
                    insertFlowDiagram(dr,scene.getId());
                }
                if(BusinessConstant.TIME_SEQUENCE.getCode().equals(dr.getCode().substring(0,6))){
                    insertSequenceDiagram(dr,scene.getId());
                }
                // todo插入其他分析类型
            });
            node1.setChildren(scenedDirectory);
            sceneNodes.add(node1);
        });
        node.setChildren(sceneNodes);
    }

    /**
     * 获取业务场景下的固定目录
     * @return List<Node>
     */
    private List<Node> getSceneFixedDirectory() {
        List<Node> fixedNodes = new ArrayList<>();
        for (BusinessConstant constant : BusinessConstant.values()){
            Node node = new Node();
            node.setCode(constant.getCode()+"."+ UUID.randomUUID().toString().replace("-", "").substring(0,6));
            node.setName(constant.getName());
            fixedNodes.add(node);
        }
        return fixedNodes;
    }

    /**
     * 插入用例图列表
     * @param node 节点
     * @param sceneId 场景Id
     */
    private void insertUseCaseDiagram(Node node,String sceneId) {
        List<Node> useCaseDiagramNodes = new ArrayList<>();
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        bySceneId.forEach(uc->{
            Node node1 = new Node();
            node1.setName(uc.getName());
            node1.setId(uc.getId());
            node1.setCode(NavigationConstants.SCENE_USE_CASE+"."+uc.getId());
            useCaseDiagramNodes.add(node1);
        });
        node.setChildren(useCaseDiagramNodes);
    }
    /**
     * 插入用例图列表
     * @param node 节点
     * @param sceneId 场景Id
     */
    private void insertFlowDiagram(Node node,String sceneId) {
        List<Node> useCaseDiagramNodes = new ArrayList<>();
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        bySceneId.forEach(uc->{
            Node node1 = new Node();
            node1.setName(uc.getName());
            node1.setId(uc.getId());
            node1.setCode(NavigationConstants.FLOW_DIAGRAM+"."+uc.getId());
            useCaseDiagramNodes.add(node1);
        });
        node.setChildren(useCaseDiagramNodes);
    }

    /**
     * 插入时序图列表
     * @param node 节点
     * @param sceneId 场景Id
     */
    private void insertSequenceDiagram(Node node,String sceneId) {
        List<Node> useCaseDiagramNodes = new ArrayList<>();
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        bySceneId.forEach(uc->{
            Node node1 = new Node();
            node1.setName(uc.getName());
            node1.setId(uc.getId());
            node1.setCode(NavigationConstants.SEQUENCE_DIAGRAM+"."+uc.getId());
            useCaseDiagramNodes.add(node1);
        });
        node.setChildren(useCaseDiagramNodes);
    }


}
