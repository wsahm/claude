package com.sunsheen.mom.design.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.constants.NavigationConstants;
import com.sunsheen.mom.design.pojo.dto.Node;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.enums.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.NavigationService;
import com.sunsheen.mom.design.util.DrawioParser;
import freemarker.template.Template;
import jakarta.annotation.Resource;

import org.jdom2.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.StringWriter;
import java.util.*;

@Service
public class NavigationServiceImpl implements NavigationService {
    @Resource
    NavigationRepository navigationRepository;
    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private UseCaseDiagramRepository useCaseDiagramRepository;
    @Resource
    private MajorRepository majorRepository;
    @Resource
    private FactoryRepository factoryRepository;
    @Resource
    private DrawioParser drawioParser;
    @Resource
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;
    @Resource
    private OperationControlViewRepository operationControlViewRepository;
    @Resource
    private OperationControlViewUnitRepository operationControlViewUnitRepository;
    @Resource
    private freemarker.template.Configuration freemarkerConfig;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private BusinessProcessDiagramRepository businessProcessDiagramRepository;
    @Resource
    private PageDesignPLRepository pageDesignPLRepository;
    @Resource
    private PageDesignSARepository pageDesignSARepository;
    @Autowired
    private SystemConfirmUseCaseEnterpriseRepository systemConfirmUseCaseEnterpriseRepository;

    @Override
    public List<Node> getNavigation(String id, String taskId, String projectId) {
        List<Node> content = transferTemplateToNodes("menu/Total.ftl");
        // 递归遍历节点，添加业务场景Id
        try {
            traverseAndModifyNodes(content, taskId, projectId);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return content;
    }

    /**
     * 主处理方法 递归
     *
     * @param nodes 节点
     */
    private void traverseAndModifyNodes(List<Node> nodes, String taskId, String projectId) throws JsonProcessingException {
        if (nodes == null) return;
        for (Node node : nodes) {
            // 如果Node为企业运营管控
            if (NavigationConstants.ENTERPRISE.equals(node.getCode())) {
                handleEnterprise(node, projectId);
            }
            // 如果Node为工厂业务运行
            if (NavigationConstants.FACTORY_OPERATION_CODE.equals(node.getCode())) {
                hadlefactoryOperations(node, projectId);
            }
            // 递归下一层
            traverseAndModifyNodes(node.getChildren(), taskId, projectId);
        }
    }

    // 处理企业运营管控层级
    private void handleEnterprise(Node node, String projectId) throws JsonProcessingException {
        List<Node> modifiedContent = new ArrayList<>();
        // 查找待添加的专业和工厂
        List<Major> majors = majorRepository.findByProjectId(projectId);
        for (Major major : majors) {
            // 构建major数据
            ObjectMapper objectMapper = new ObjectMapper();
            List<Node> content = transferTemplateToNodes("menu/Major.ftl");
            String jsonString = objectMapper.writeValueAsString(content);
            String replace = jsonString.replace("majorCode", "E"+major.getCode())
                    .replace("majorName", major.getName())
                    .replace("majorId", major.getId().toString());
            List<Node> majorNode = objectMapper.readValue(replace, new TypeReference<List<Node>>() {
            });
            List<Node> factoryList = new ArrayList<>();
            List<Factory> factories = factoryRepository.findByMajorId(String.valueOf(major.getId()));
            for (Factory factory : factories) {
                // 构建工厂数据
                List<Node> factoryContent = transferTemplateToNodes("menu/企业运营管控-工厂框架.ftl");

                // 如果无工厂模型数据，移除factoryContent中，code为FD的节点
                if(factory.getPhysicalModel()==null||factory.getPhysicalModel().isEmpty()){
                    Node node1 = factoryContent.getFirst();
                    node1.getChildren().removeIf(fnode-> NavigationConstants.FACTORY_MODEL.equals(fnode.getCode()));
                }

                String factoryJsonString = objectMapper.writeValueAsString(factoryContent);
                String factoryReplace = factoryJsonString.replace("majorCode", major.getCode())
                        .replace("factoryId", factory.getId())
                        .replace("factoryCode", NavigationConstants.ENTERPRISE_FACTORY + "." + factory.getCode())
                        .replace("factoryName", factory.getName());
                List<Node> factoryNodeContent = objectMapper.readValue(factoryReplace, new TypeReference<List<Node>>() {
                });
                // 构建子数据
                traverseEnterpriseFactory(factoryNodeContent, projectId);
                factoryList.addAll(factoryNodeContent);
            }
            majorNode.getFirst().setChildren(factoryList);
            modifiedContent.addAll(majorNode);
        }
        node.setChildren(modifiedContent);
    }

    private void traverseEnterpriseFactory(List<Node> nodes, String projectId) {
        if (nodes == null) return;
        for (Node node : nodes) {
            // 处理生产管控
            if (NavigationConstants.PRODUCTION_CONTROL.equals(node.getCode())) {
                // 第一层 生产管控视图
                List<Node> viewNodes = new ArrayList<>();
                List<OperationControlView> operationControlViews = operationControlViewRepository.findByProjectId(projectId);
                for (OperationControlView operationControlView : operationControlViews) {
                    // 添加视图
                    Node factoryViewNode = new Node(NavigationConstants.BUSINESS_SCENE_ENTERPRISE + "." + operationControlView.getId(), operationControlView.getName(), null, operationControlView.getId().toString(), null);
                    List<Node> factoryViewNodeChildren = new ArrayList<>();
                    //  添加视图下固定菜单
                    for (ProductionControlEnums productionControlEnums : ProductionControlEnums.values()) {
                        Node nodeL1 = new Node(productionControlEnums.getCode(), productionControlEnums.getName(), null, null, null);
                        // 如果是视图分析
                        if (productionControlEnums.getCode().equals("VA")) {
                            List<Node> L2 = new ArrayList<>();
                            // 添加固定菜单
                            for (ProductionControlL2Enums productionControlL2Enums : ProductionControlL2Enums.values()) {
                                Node fixed = new Node(productionControlL2Enums.getCode()+ "." + operationControlView.getId(), productionControlL2Enums.getName(), null, String.valueOf(operationControlView.getId()), null);
                                // 添加视图单元
                                List<Node> unitnodes = new ArrayList<>();

                                // 时序交互
                                if (productionControlL2Enums.getCode().equals(ProductionControlL2Enums.TIME_SEQUENCE.getCode())){
                                    List<SystemConfirmUseCaseEnterprise> systemConfirmUseCaseEnterprises = systemConfirmUseCaseEnterpriseRepository.findByOperationControlViewId(operationControlView.getId());
                                    if (systemConfirmUseCaseEnterprises!=null&&!systemConfirmUseCaseEnterprises.isEmpty()){
                                        systemConfirmUseCaseEnterprises.forEach(scue->{
                                            unitnodes.add(new Node(ProductionControlL2Enums.TIME_SEQUENCE.getCode()+"NODE."+scue.getId(),scue.getName(),null,scue.getId(),null));

                                        });
                                    }else {
                                        unitnodes.add(new Node(ProductionControlL2Enums.TIME_SEQUENCE.getCode()+"NODE."+operationControlView.getId(),"查询",null,null,null));
                                        unitnodes.add(new Node(ProductionControlL2Enums.TIME_SEQUENCE.getCode()+"NODE."+operationControlView.getId(),"选择 ",null,null,null));
                                    }
                                }

                                fixed.setChildren(unitnodes);
                                L2.add(fixed);
                            }
                            nodeL1.setChildren(L2);
                        }

                        // 如果是视图设计
                        if (productionControlEnums.getCode().equals("VD")) {
                            List<Node> L2 = new ArrayList<>();
                            for (PageDesignEnums pageDesignEnums : PageDesignEnums.values()) {
                                Node nodeL2 = new Node(pageDesignEnums.getCode(), pageDesignEnums.getName(), null, null, null);
                                // 临时 增加节点
                                setBPLOGICNode(nodeL2);
                                L2.add(nodeL2);

                            }
                            nodeL1.setChildren(L2);
                        }
                        factoryViewNodeChildren.add(nodeL1);
                    }
                    factoryViewNode.setChildren(factoryViewNodeChildren);
                    viewNodes.add(factoryViewNode);
                }
                node.setChildren(viewNodes);
            }

            // 继续递归
            traverseEnterpriseFactory(node.getChildren(), projectId);

        }

    }

    // 企业运营管控-页面，业务逻辑流子项
    private void setBPLOGICNode(Node nodeL2) {
        if(nodeL2.getCode().equals(PageDesignEnums.PLOGIC.getCode())){
            List<Node> unitnodes = new ArrayList<>();
            unitnodes.add(new Node(PageDesignEnums.PLOGIC.getCode()+"NODE."+"1","查询",null,null,null));
            unitnodes.add(new Node(PageDesignEnums.PLOGIC.getCode()+"NODE."+"2","选择 ",null,null,null));
            nodeL2.setChildren(unitnodes);
        }else if (nodeL2.getCode().equals(PageDesignEnums.BLOGIC.getCode())){
            List<Node> unitnodes = new ArrayList<>();
            unitnodes.add(new Node(PageDesignEnums.BLOGIC.getCode()+"NODE."+"1","查询",null,null,null));
            unitnodes.add(new Node(PageDesignEnums.BLOGIC.getCode()+"NODE."+"2","选择 ",null,null,null));
            nodeL2.setChildren(unitnodes);
        }
    }

    // 处理工厂业务运行层级
    private void hadlefactoryOperations(Node node, String projectId) throws JsonProcessingException {
        List<Node> modifiedContent = new ArrayList<>();
        // 查找待添加的专业和工厂
        List<Major> majors = majorRepository.findByProjectId(projectId);
        for (Major major : majors) {
            // 构建major数据
            ObjectMapper objectMapper = new ObjectMapper();
            List<Node> content = transferTemplateToNodes("menu/Major.ftl");
            String jsonString = objectMapper.writeValueAsString(content);
            String replace = jsonString.replace("majorCode", major.getCode())
                    .replace("majorName", major.getName())
                    .replace("majorId", major.getId().toString());
            List<Node> majorNode = objectMapper.readValue(replace, new TypeReference<List<Node>>() {
            });
            List<Node> factoryList = new ArrayList<>();
            List<Factory> factories = factoryRepository.findByMajorId(String.valueOf(major.getId()));
            for (Factory factory : factories) {
                // 构建工厂数据
                List<Node> factoryContent = transferTemplateToNodes("menu/工厂业务运行-工厂框架.ftl");
                String factoryJsonString = objectMapper.writeValueAsString(factoryContent);
                String factoryReplace = factoryJsonString.replace("majorCode", major.getCode())
                        .replace("factoryId", factory.getId())
                        .replace("factoryCode", NavigationConstants.FACTORY + "." + factory.getCode())
                        .replace("factoryName", factory.getName());
                List<Node> factoryNodeContent = objectMapper.readValue(factoryReplace, new TypeReference<List<Node>>() {
                });
                // 递归构建场景
                traverseAndModifyNodes4Scene(factoryNodeContent, factory.getId());
                factoryList.addAll(factoryNodeContent);
            }
            majorNode.getFirst().setChildren(factoryList);
            modifiedContent.addAll(majorNode);
        }
        node.setChildren(modifiedContent);
    }

    /**
     * 工厂业务运行下，构建业务场景、页面设计
     *
     * @param nodes 节点
     */
    private void traverseAndModifyNodes4Scene(List<Node> nodes, String factoryId) throws JsonProcessingException {
        if (nodes == null) return;
        for (Node node : nodes) {
            // 如果节点code为业务场景
            if (NavigationConstants.FACTORY_SCENE.equals(node.getCode())) {
                // 插入业务场景
                insertSceneNodes(node, factoryId);
            }
            // 如果节点code为页面设计
            if (NavigationConstants.PAGE_DESIGN.equals(node.getCode())) {
                // 插入页面设计
                insertPageDesign(node, factoryId);
            }
            // 如果节点为工厂业务流程
            if (NavigationConstants.FACTORY_BUSINESS_PROCESS.equals(node.getCode())) {
                // 插入子项
                insertFactoryBusinessProcess(node, factoryId);
            }
            // 如果节点为数据库设计
            if (NavigationConstants.ERD.equals(node.getCode())) {
                // 插入子项
                insertERDChildren(node, factoryId);
            }
            // 递归下一层
            traverseAndModifyNodes4Scene(node.getChildren(), factoryId);
        }
    }

    /**
     * 插入数据库设计子项
     */
    private void insertERDChildren(Node node, String factoryId) {
        List<Scene> scenes = sceneRepository.findByFactoryId(factoryId);

        // 取域，去重
        List<String> businessAreaNames = scenes.stream().map(Scene::getBusinessAreaName).filter(Objects::nonNull).distinct().toList();

        List<Node> areaNodes = businessAreaNames.stream().map(businessAreaName -> {
            Node areaNode = new Node();
            areaNode.setName(businessAreaName);
            areaNode.setId(factoryId);
            areaNode.setCode(NavigationConstants.BUSINESS_AREA_NAME);
            areaNode.setChildren(insertAreaSceneChildren(areaNode,factoryId));
            return areaNode;
        }).toList();

        node.setChildren(areaNodes);
    }

    /**
     * 插入业务域下的场景
     */
    private List<Node> insertAreaSceneChildren(Node node, String factoryId) {
        List<Scene> scenes = sceneRepository.findByBusinessAreaNameAndFactoryId(node.getName(), factoryId);
        List<Node> sceneNodes = scenes.stream().map(scene -> {
            Node sceneNode = new Node();
            sceneNode.setId(scene.getId());
            sceneNode.setCode(NavigationConstants.BUSINESS_AREA_SCENE+"."+scene.getId());
            sceneNode.setName(scene.getName());
            return sceneNode;
        }).toList();
        return sceneNodes;
    }

    // 插入页面设计
    private void insertPageDesign(Node node, String factoryId) {
        List<Node> sceneNodes = new ArrayList<>();
        List<Scene> all = sceneRepository.findByFactoryId(factoryId);
        all.forEach(scene -> {
            Node sceneNode = new Node();
            sceneNode.setId(scene.getId());
            sceneNode.setName(scene.getName());
            sceneNode.setCode(NavigationConstants.PD_BUSINESS_SCENE + "." + scene.getId());
            List<Node> usecaseNodes = new ArrayList<>();
            List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(scene.getId());
            useCaseDiagrams.forEach(uc -> {
                Node ucNode = new Node();
                ucNode.setId(uc.getId());
                ucNode.setCode(NavigationConstants.UNIT + "." + uc.getId());
                ucNode.setName(uc.getName());
                ucNode.setChildren(generatePageDesignFixedMenu(uc.getId()));
                usecaseNodes.add(ucNode);
            });
            sceneNode.setChildren(usecaseNodes);
            sceneNodes.add(sceneNode);
        });
        node.setChildren(sceneNodes);
    }

    /**
     * 生成页面设计固定菜单
     *
     * @return
     */
    private List<Node> generatePageDesignFixedMenu(String id) {
        List<Node> fixedNodes = new ArrayList<>();
        for (FactoryOperationsPageDesignEnums constant : FactoryOperationsPageDesignEnums.values()) {
            Node node = new Node();
            node.setCode(constant.getCode() + "." + id);
            node.setName(constant.getName());
            node.setId(id);
            // 加用例图中的确认系统用例
            List<Element> derivativeSystemUseCase2 = drawioParser.getDerivativeSystemUseCase(useCaseDiagramRepository.findById(id).get().getDiagramContent());

            if (derivativeSystemUseCase2 != null) {
                // 视图
                if (constant.getCode().equals(FactoryOperationsPageDesignEnums.VIEW.getCode())) {
                    List<Node> newnodes = new ArrayList<>();
                    derivativeSystemUseCase2.forEach(duc -> {
                        Node node1 = new Node();
                        node1.setId(duc.getAttributeValue("id"));
                        node1.setName(duc.getAttributeValue("value"));
                        node1.setCode(NavigationConstants.VIEW_NODE);
                        newnodes.add(node1);
                    });
                    node.setChildren(newnodes);
                }

                // 页面逻辑流
                if (constant.getCode().equals(FactoryOperationsPageDesignEnums.PLOGIC.getCode())) {
                    List<Node> newnodes = new ArrayList<>();
                    List<PageDesignPL> pageDesignPLS = pageDesignPLRepository.findByUseCaseDiagramId(id);
                    pageDesignPLS.forEach(pl -> {
                        Node node1 = new Node();
                        node1.setId(pl.getId());
                        node1.setName(pl.getName());
                        node1.setCode(NavigationConstants.PLOGIC_NODE+pl.getId());
                        newnodes.add(node1);
                    });
                    node.setChildren(newnodes);
                }

                // 业务逻辑流
                if (constant.getCode().equals(FactoryOperationsPageDesignEnums.BLOGIC.getCode())) {
                    List<Node> newnodes = new ArrayList<>();
                    List<PageDesignSA> pageDesignSAS = pageDesignSARepository.findByUseCaseDiagramId(id);
                    pageDesignSAS.forEach(sa -> {
                        Node node1 = new Node();
                        node1.setId(sa.getId());
                        node1.setName(sa.getName());
                        node1.setCode(NavigationConstants.BLOGIC_NODE+sa.getId());
                        newnodes.add(node1);
                    });
                    node.setChildren(newnodes);
                }
            }
            fixedNodes.add(node);
        }
        return fixedNodes;
    }

    /**
     * 插入业务场景、设置固定目录、并在固定目录下插入各类列表
     *
     * @param node 节点
     */
    private void insertSceneNodes(Node node, String factoryId) {
        List<Node> sceneNodes = new ArrayList<>();
        List<Scene> all = sceneRepository.findByFactoryId(factoryId);
        all.forEach(scene -> {
            Node node1 = new Node();
            node1.setId(scene.getId());
            node1.setName(scene.getName());
            node1.setCode(NavigationConstants.BUSINESS_SCENE + "." + scene.getId());
            // 设置场景的目录
            List<Node> scenedDirectory = getSceneFixedDirectory();
            scenedDirectory.forEach(dr -> {
                //如果节点code为用例分析,插入用例图列表
                if (BusinessConstant.USE_CASE_ANALYSIS.getCode().equals(dr.getCode().substring(0, 5))) {
                    insertUseCaseDiagram(dr, scene.getId());
                }
                if (BusinessConstant.PROCESS.getCode().equals(dr.getCode().substring(0, 5))) {
                    insertFlowDiagram(dr, scene.getId());
                }
                if (BusinessConstant.TIME_SEQUENCE.getCode().equals(dr.getCode().substring(0, 6))) {
                    insertSequenceDiagram(dr, scene.getId());
                }
                if (BusinessConstant.FUNCTION.getCode().equals(dr.getCode().substring(0, 3))) {
                    dr.setCode(BusinessConstant.FUNCTION.getCode() + "." + scene.getId());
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
     *
     * @return List<Node>
     */
    private List<Node> getSceneFixedDirectory() {
        List<Node> fixedNodes = new ArrayList<>();
        for (BusinessConstant constant : BusinessConstant.values()) {
            Node node = new Node();
            node.setCode(constant.getCode() + "." + UUID.randomUUID().toString().replace("-", "").substring(0, 6));
            node.setName(constant.getName());
            fixedNodes.add(node);
        }
        return fixedNodes;
    }

    /**
     * 插入用例图列表
     *
     * @param node    节点
     * @param sceneId 场景Id
     */
    private void insertUseCaseDiagram(Node node, String sceneId) {
        List<Node> useCaseDiagramNodes = new ArrayList<>();
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        bySceneId.forEach(uc -> {
            Node node1 = new Node();
            node1.setName(uc.getName());
            node1.setId(uc.getId());
            node1.setCode(NavigationConstants.SCENE_USE_CASE + "." + uc.getId());
            useCaseDiagramNodes.add(node1);
        });
        node.setChildren(useCaseDiagramNodes);
    }

    /**
     * 插入流程图列表
     *
     * @param node    节点
     * @param sceneId 场景Id
     */
    private void insertFlowDiagram(Node node, String sceneId) {
        List<Node> useCaseDiagramNodes = new ArrayList<>();
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        bySceneId.forEach(uc -> {
            Node node1 = new Node();
            node1.setName(uc.getName());
            node1.setId(uc.getId());
            node1.setCode(NavigationConstants.FLOW_DIAGRAM + "." + uc.getId());
            useCaseDiagramNodes.add(node1);
        });
        node.setChildren(useCaseDiagramNodes);
    }

    /**
     * 插入时序图列表
     *
     * @param node    节点
     * @param sceneId 场景Id
     */
    private void insertSequenceDiagram(Node node, String sceneId) {
        List<Node> useCaseDiagramNodes = new ArrayList<>();
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        bySceneId.forEach(uc -> {
            Node node1 = new Node();
            List<Node> node1Children = new ArrayList<>();
            node1.setName(uc.getName());
            node1.setId(uc.getId());
            node1.setCode(NavigationConstants.SEQUENCE_DIAGRAM + "." + uc.getId());
            List<Element> derivativeSystemUseCase = drawioParser.getDerivativeSystemUseCase(uc.getDiagramContent());
            if (derivativeSystemUseCase != null) {
                derivativeSystemUseCase.forEach(duc -> {
                    String itemId = duc.getAttributeValue("id");
                    String ducName = duc.getAttributeValue("value");
                    SystemUseCaseConfirm systemUseCaseConfirm = systemUseCaseConfirmRepository.findByItemId(itemId);
                    if (systemUseCaseConfirm != null) {
                        Node childrenNode = new Node();
                        childrenNode.setId(systemUseCaseConfirm.getId());
                        childrenNode.setName(ducName);
                        childrenNode.setCode(NavigationConstants.SEQUENCE_DIAGRAM_CHILDREN + "." + systemUseCaseConfirm.getId());
                        node1Children.add(childrenNode);
                    }
                });
                node1.setChildren(node1Children);
            }
            useCaseDiagramNodes.add(node1);
        });
        node.setChildren(useCaseDiagramNodes);
    }

    private List<String> getNodesName(String content){
        List<String> nodeNames = new ArrayList<>();

        ObjectMapper objectMapper = new ObjectMapper();

        // 解析字符串为JsonNode
        JsonNode rootNode = null;
        try {
            rootNode = objectMapper.readTree(content);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        // 获取nodes数组
        JsonNode nodesArray = rootNode.get("nodes");

        // 遍历nodes数组，提取每个node的name
        if (nodesArray != null && nodesArray.isArray()) {
            for (JsonNode node : nodesArray) {
                JsonNode nameNode = node.get("name");
                if (nameNode != null && nameNode.isTextual()) {
                    nodeNames.add(nameNode.asText());
                }
            }
        }

        return nodeNames;
    }


    @Override
    public List<Node> getSceneTree(String projectId) {
        List<Node> sceneNodes = new ArrayList<>();
        List<Major> majors = majorRepository.findByProjectId(String.valueOf(projectId));

        List<Scene> allScenes = new ArrayList<>();

        for (Major major : majors) {
            List<Factory> factories = factoryRepository.findByMajorId(String.valueOf(major.getId()));
            for (Factory factory : factories) {
                List<Scene> scenes = sceneRepository.findByFactoryId(factory.getId());
                allScenes.addAll(scenes);
            }
        }
        allScenes.forEach(scene -> {
            Node node1 = new Node();
            node1.setId(scene.getId());
            node1.setName(scene.getName());
            node1.setCode(NavigationConstants.BUSINESS_SCENE + "." + scene.getId());
            // 设置场景的目录
            List<Node> scenedDirectory = getSceneFixedDirectory();
            scenedDirectory.forEach(dr -> {
                //如果节点code为用例分析,插入用例图列表
                if (BusinessConstant.USE_CASE_ANALYSIS.getCode().equals(dr.getCode().substring(0, 5))) {
                    insertUseCaseDiagram(dr, scene.getId());
                }
                if (BusinessConstant.PROCESS.getCode().equals(dr.getCode().substring(0, 5))) {
                    insertFlowDiagram(dr, scene.getId());
                }
                if (BusinessConstant.TIME_SEQUENCE.getCode().equals(dr.getCode().substring(0, 6))) {
                    insertSequenceDiagram(dr, scene.getId());
                }
                if (BusinessConstant.FUNCTION.getCode().equals(dr.getCode().substring(0, 3))) {
                    dr.setCode(BusinessConstant.FUNCTION.getCode() + "." + scene.getId());
                }
                // todo插入其他分析类型
            });
            node1.setChildren(scenedDirectory);
            sceneNodes.add(node1);
        });
        return sceneNodes;
    }

    @Override
    public List<Node> getPgTree(String projectId) {
        List<Node> sceneNodes = new ArrayList<>();
        List<Major> majors = majorRepository.findByProjectId(String.valueOf(projectId));

        List<Scene> allScenes = new ArrayList<>();

        for (Major major : majors) {
            List<Factory> factories = factoryRepository.findByMajorId(String.valueOf(major.getId()));
            for (Factory factory : factories) {
                List<Scene> scenes = sceneRepository.findByFactoryId(factory.getId());
                allScenes.addAll(scenes);
            }
        }
        allScenes.forEach(scene -> {
            Node sceneNode = new Node();
            sceneNode.setId(scene.getId());
            sceneNode.setName(scene.getName());
            sceneNode.setCode(NavigationConstants.BUSINESS_SCENE + "." + scene.getId());
            List<Node> usecaseNodes = new ArrayList<>();
            List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(scene.getId());
            useCaseDiagrams.forEach(uc -> {
                Node ucNode = new Node();
                ucNode.setId(uc.getId());
                ucNode.setCode(NavigationConstants.UNIT + "." + uc.getId());
                ucNode.setName(uc.getName());
                ucNode.setChildren(generatePageDesignFixedMenu(uc.getId()));
                usecaseNodes.add(ucNode);
            });
            sceneNode.setChildren(usecaseNodes);
            sceneNodes.add(sceneNode);
        });
        return sceneNodes;
    }

    /**
     * 获取工厂业务流程子项固定菜单
     * @param bpdId 工厂业务流程id
     * @return List<Node>
     */
    public List<Node> getBPDChildren(String bpdId){
        try {
            Map<String, Object> dataModel = new HashMap<>();
            dataModel.put("bpdId",bpdId);
            Template template = freemarkerConfig.getTemplate("menu/FBPS.ftl");
            try (StringWriter writer = new StringWriter()) {
                template.process(dataModel, writer);
                String jsonString = writer.toString();
                List<Node> nodes = objectMapper.readValue(jsonString, new TypeReference<List<Node>>() {
                });
                return nodes;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 插入工厂业务流程子项
     * @param node 节点
     * @param factoryId 工厂Id
     */
    private void insertFactoryBusinessProcess(Node node, String factoryId) {
        List<Node> nodes = new ArrayList<>();
        List<BusinessProcessDiagram> businessProcessDiagrams = businessProcessDiagramRepository.findByFactoryId(factoryId);
        businessProcessDiagrams.forEach(bpd->{
            Node node1 = new Node();
            node1.setId(bpd.getId());
            node1.setName(bpd.getName());
            node1.setCode(NavigationConstants.FACTORY_BUSINESS_PROCESS + "." + bpd.getId());
            node1.setChildren(getBPDChildren(bpd.getId()));
            nodes.add(node1);
        });
        node.setChildren(nodes);
    }

    /**
     * 将模板转换为nodes
     */
    public List<Node> transferTemplateToNodes(String template){
        try {
            Template templ = freemarkerConfig.getTemplate(template);
            String jsonString = templ.toString();
            List<Node> nodes = objectMapper.readValue(jsonString, new TypeReference<List<Node>>() {
            });
            return nodes;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 将模板转换为nodes 带替代参数
     */
    public List<Node> transferTemplateToNodes(String template,Map<String,Object> parameters){
        try {
            Template templ = freemarkerConfig.getTemplate(template);
            StringWriter stringWriter = new StringWriter();
            templ.process(parameters,stringWriter);

            String jsonString = stringWriter.toString();
            List<Node> nodes = objectMapper.readValue(jsonString, new TypeReference<List<Node>>() {
            });
            return nodes;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
