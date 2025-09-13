package com.sunsheen.mom.design.service.impl;

import java.util.Map;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.controller.UseCaseDiagramController;
import com.sunsheen.mom.design.pojo.entity.BusinessObject;
import com.sunsheen.mom.design.pojo.entity.Role;
import com.sunsheen.mom.design.pojo.entity.Scene;           // 引用场景
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;  // 引用用例图
import com.sunsheen.mom.design.pojo.entity.BusinessObjectDataItem;
import com.sunsheen.mom.design.repository.BusinessObjectRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.service.UseCaseDiagramService;
import com.sunsheen.mom.design.service.XmlModelService;
import com.sunsheen.mom.design.service.SystemRoleModuleRelationService;
import com.sunsheen.mom.design.service.BusinessObjectService;
import com.sunsheen.mom.design.service.BusinessObjectDataItemService;
import com.sunsheen.mom.design.service.RoleService;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.print.DocFlavor.STRING;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

/**
 * XML 模型服务实现类
 * 提供生成 XML 模型和 UML 模型的功能
 */
@Service
public class XmlModelServiceImpl implements XmlModelService {

    @Resource
    private SceneRepository sceneRepository;
    @Autowired
    private UseCaseDiagramService useCaseDiagramService; // 注入接口而非实现类
    @Autowired
    private SystemRoleModuleRelationService systemRoleModuleRelationService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private BusinessObjectService  businessObjectService;
    @Autowired
    private BusinessObjectDataItemService businessObjectDataItemService;
    
    // 辅助类用于传递XML片段和参与者列表
    private static class ModelDefinitionResult {
        String xmlContent;
        List<ActorEntity> actorList;
        List<UseCaseEntity> useCaseList; // 收集所有业务用例
    
        ModelDefinitionResult(String xmlContent, List<ActorEntity> actorList, List<UseCaseEntity> useCaseList) {
            this.xmlContent = xmlContent;
            this.actorList = actorList;
            this.useCaseList = useCaseList;
        }
    }

    private static class UseCasePackageResult {
        String xmlContent;
        List<ActorEntity> actorList;
        List<UseCaseEntity> useCaseList; // 当前Package中的业务用例
    
        UseCasePackageResult(String xmlContent, List<ActorEntity> actorList, List<UseCaseEntity> useCaseList) {
            this.xmlContent = xmlContent;
            this.actorList = actorList;
            this.useCaseList = useCaseList;
        }
    }

    // 缓存实体信息
    private List<Entity> entities = new ArrayList<>();
    // 实体ID映射
    private Map<Integer, List<BusinessObjectDataItem>> entityDataItemMap = new HashMap<>();
    // 实体的数据项数据结构
    private static class EntityDataItem {
        private int id; 
        private String name; 
        private String type; 
        private String body; 
    }
    // 实体数据结构
    private static class Entity {
        private int id; 
        private String name;        // 实体名
        private String umlEntityId; // UML 实体的xmi:id（预生成）
        private List<EntityDataItem> dataItems = new ArrayList<>(); 
        //public Entity(int id, String name,List<EntityDataItem> dataItems) {
        public Entity(int id, String name) {
            this.id = id;
            this.name = name;
            // 预生成UML 实体的ID（固定格式）
            this.umlEntityId = "_Entity_" + id;
            //this.dataItems = dataItems;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getUmlEntityId() { return umlEntityId; }
        // public List<EntityDataItem> getDataItems() { return dataItems; }
    };

    // 缓存系统用户信息
    private List<SystemUser> systemUsers = new ArrayList<>();
    // 系统用户ID映射（加速查询）
    private Map<Integer, SystemUser> systemUserMap = new HashMap<>();
    // 系统用户数据结构
    private static class SystemUser {
        private int roleId;         // 角色ID
        private String roleName;    // 角色名称
        private String umlActorId;  // UML Actor的xmi:id（预生成）

        public SystemUser(int roleId, String roleName) {
            this.roleId = roleId;
            this.roleName = roleName;
            // 预生成UML Actor的ID（固定格式）
            this.umlActorId = "_SystemUser_" + roleId;
        }

        // Getter方法
        public int getRoleId() { return roleId; }
        public String getRoleName() { return roleName; }
        public String getUmlActorId() { return umlActorId; }
    }

    /**
     * 生成一个简单的 XML 模型文件
     *
     * @return 返回生成的 XML 字符串
     */
    @Override
    public String generateXmlModel() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<model>\n");
        xmlBuilder.append("    <name>1111111111111111111Sample Model</name>\n");
        xmlBuilder.append("    <version>1.0</version>\n");
        xmlBuilder.append("</model>");
        return xmlBuilder.toString();
    }

    /**
     * 生成完整的 UML 模型文件
     *
     * @return 返回生成的 UML 模型 XML 字符串
     */
    @Override
    public String generateUmlModel(String sceneName) {
        // 初始化方法，每生成一次模型都会调用一次
        initDB();
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append(generateUmlModelHeader());
        
        // 获取模型定义、参与者列表和业务用例列表
        ModelDefinitionResult modelResult = generateUmlModelDefinition(sceneName);
        xmlBuilder.append(modelResult.xmlContent);
        
        
        // 传入参与者和业务用例列表生成Profile
        xmlBuilder.append(generateUmlProfileTagDefinition(modelResult.actorList, modelResult.useCaseList));
        
        xmlBuilder.append(generateUmlModelTail());
        return xmlBuilder.toString();
    }

    // 初始化方法，每生成一次模型都会调用一次
    private void initDB() {
        System.out.println("开始初始化系统用户信息...");
        // 从数据库获取所有需要的角色ID
        try {
            // 清空原有缓存，避免多次调用时累积重复数据
            systemUsers.clear();
            systemUserMap.clear();
            List<Long> roleIdList = systemRoleModuleRelationService.getRoleIds();
            if (roleIdList != null && !roleIdList.isEmpty()) {
                for (Long roleId : roleIdList) {
                    int id = roleId.intValue();
                    // 判断该roleId是否已存在于缓存中，避免重复添加
                    if (systemUserMap.containsKey(id)) {
                        System.out.println("角色ID已存在，跳过重复数据：" + id);
                        continue;
                    }
                    Role role = roleService.getRoleById(id);
                    if (role != null) {
                        // 构建系统用户对象并加入缓存
                        SystemUser user = new SystemUser(id, role.getName());
                        systemUsers.add(user);
                        systemUserMap.put(id, user);
                    } else {
                        System.out.println("未找到对应的角色信息的角色ID：" + id);
                    }
                }
            }
            //System.out.println("系统用户信息初始化完成，共加载数据条数："+systemUsers.size());
        } catch (Exception e) {
            System.out.println("初始化系统用户信息失败:"+e.getMessage());
        }

        // 从数据库获取所有需要的实体数据与实体的数据项数据
        try {
            entities.clear();
            entityDataItemMap.clear();
            // 获取所有业务对象数据
            List<BusinessObject> objects = businessObjectService.findAll();
            // 将业务对象转存为实体数据结构
            entities = objects.stream().map(entity -> new Entity(entity.getId(), entity.getName())).collect(Collectors.toList());
            if (entities != null && !entities.isEmpty()) {
                // 遍历实体数据，获取每个实体ID对应的数据项数据
                for (Entity entity : entities) {
                    int id = entity.getId();
                    // 依据实体ID获取所有数据项数据,实体ID与数据项数据是1对多的关系
                    List<BusinessObjectDataItem> entityDataItems = businessObjectDataItemService.findByBusinessObjectId(id);
                    // 处理实体数据与数据项数据
                    
                    // 保存实体数据与对应的数据项数据
                    entityDataItemMap.put(id, entityDataItems);
                }
            }
        } catch (Exception e) {
            System.out.println("初始化实体信息失败:"+e.getMessage());
        }

    }

    /**
     * 生成 UML 模型头
     *
     * @return 返回 UML 模型头的 XML 字符串
     */
    private String generateUmlModelHeader() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<xmi:XMI xmi:version=\"20131001\" xmlns:xmi=\"http://www.omg.org/spec/XMI/20131001\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:BusinessBoundaryNode=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8\" xmlns:BusinessDataflowDiagram=\"http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9\" xmlns:BusinessFlowDiagram=\"http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9\" xmlns:BusinessObjectNode=\"http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0\" xmlns:BusinessRoleNode=\"http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0\" xmlns:BusinessScenarioNode=\"http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioRelationships=\"http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioUnitNode=\"http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2\" xmlns:BusinessStateMachineNode=\"http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0\" xmlns:BusinessStateMachineRefinement=\"http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0\" xmlns:BusinessUseCaseNode=\"http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2\" xmlns:DataflowOneFlow=\"http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2\" xmlns:DataflowOneNode=\"http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2\" xmlns:EnterpriseNode=\"http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9\" xmlns:Entity=\"http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1\" xmlns:EntityObjectRefinement=\"http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1\" xmlns:EntityRelationships=\"http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1\" xmlns:ModuleAndUseCaseRefinement=\"http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9\" xmlns:ProcessNode=\"http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5\" xmlns:RoleAndUserRefinement=\"http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0\" xmlns:SystemAndBusinessUseCaseRefinement=\"http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3\" xmlns:SystemInteractObject=\"http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9\" xmlns:SystemInteractTransition=\"http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionControl=\"http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionDiagram=\"http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9\" xmlns:SystemModule=\"http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9\" xmlns:SystemModuleRelationships=\"http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9\" xmlns:SystemUseCaseNode=\"http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3\" xmlns:SystemUseCaseRelationships=\"http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3\" xmlns:SystemUserNode=\"http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0\" xmlns:ecore=\"http://www.eclipse.org/emf/2002/Ecore\" xmlns:uml=\"http://www.omg.org/spec/UML/20131001\" xsi:schemaLocation=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkZYbWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78b4bWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78VIbWEfCie9CaiW1dww http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3qs0Sy8EfCfD_nfswUzEA http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3rT5iy8EfCfD_nfswUzEA http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm4qYIcHEfCNePBS8L8VqA http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm54gIcHEfCNePBS8L8VqA http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkfobWEfCie9CaiW1dww http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXPC7LEfCqVsKRFCaAbg http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXVS7LEfCqVsKRFCaAbg http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2 /MOMRequirementProfile/BusinessUseCase.profile.uml#_iab3AHKgEfCiz768AhFuug http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1W3YbWEfCie9CaiW1dww http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1WtIbWEfCie9CaiW1dww http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Q0A00YbWEfCie9CaiW1dww http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRUXkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRcHkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVT4YHkREfCuaYjIgUJ1VA http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbLIcWEfCGfp6h1B-Tzw http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5 ../MOMRequirementProfile/ProcessAnalyze.profile.uml#_qNyMxIcTEfCGfp6h1B-Tzw http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvSS7UEfCRDeTnjAkHVQ http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQcnIcNEfCUvbg0rhJtzg http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTc8IcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdGIcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdNocqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdXocqEfCPMIyI_oAOag http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BaipIcWEfCGfp6h1B-Tzw http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbIYcWEfCGfp6h1B-Tzw http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVOAUIcNEfCUvbg0rhJtzg http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQckYcNEfCUvbg0rhJtzg http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvLC7UEfCRDeTnjAkHVQ\">\n");
        return xmlBuilder.toString();
    }

    /**
     * 生成 UML 模型尾
     *
     * @return 返回 UML 模型尾的 XML 字符串
     */
    private String generateUmlModelTail() {
        return "</xmi:XMI>\n";
    }

    /**
     * 生成 UML 模型定义
     *
     * @return 返回 UML 模型定义的 XML 字符串
     */
    private ModelDefinitionResult generateUmlModelDefinition(String sceneName) {
        List<Scene> scenes = sceneRepository.findAll();
        StringBuilder xmlBuilder = new StringBuilder();
        List<ActorEntity> allActorList = new ArrayList<>();
        List<UseCaseEntity> allUseCaseList = new ArrayList<>(); // 汇总所有业务用例
        if (!scenes.isEmpty()) {
            for (Scene scene : scenes) {
                if(!sceneName.equals(scene.getName())) {
                    continue;
                }
                xmlBuilder.append("  <uml:Model xmi:id=\"")
                        .append(scene.getId())
                        .append("\" name=\"")
                        .append(escapeXml(scene.getName()))
                        .append("\">\n");
                xmlBuilder.append("    <!-- 系统分析顶层Package -->\n");
                xmlBuilder.append("    <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemAnalyzePackageID\" name=\"SystemAnalyze\">\n");
                
                // 生成概念实体定义Package
                xmlBuilder.append(generateConceptEntityPackage(scene.getId(), allActorList));

                // 生成系统用户Package
                xmlBuilder.append(generateSystemUserPackage());

                // 获取当前场景的用例包和业务用例
                UseCasePackageResult packageResult = generateSystemUseCasePackage(scene.getId());
                xmlBuilder.append(packageResult.xmlContent);
                allActorList.addAll(packageResult.actorList);
                allUseCaseList.addAll(packageResult.useCaseList); // 收集业务用例     
                
                xmlBuilder.append("    </packagedElement>\n"); // SystemAnalyzePackage
                xmlBuilder.append("  </uml:Model>\n");
            }
        } else {
            xmlBuilder.append("  <uml:Model xmi:id=\"uml:id\" name=\"UML_Model\">\n");
            xmlBuilder.append("  </uml:Model>\n");
        }
        

    
        return new ModelDefinitionResult(xmlBuilder.toString(), allActorList, allUseCaseList);
    }

    /**
     * 生成UML Profile标签定义（整合参与者和业务用例）
     * @param actorList 所有参与者列表
     * @param useCaseList 所有业务用例列表
     * @return 整合后的Profile XML
     */
    private String generateUmlProfileTagDefinition(List<ActorEntity> actorList, List<UseCaseEntity> useCaseList) {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- UML Profile标签定义 -->\n");

        // 生成系统用户Profile
        xmlBuilder.append(generateSystemUserProfileDefinition());

        // 构建“参与者ID→系统用户ID”的映射
        Map<String, String> actorToSystemUserMap = new HashMap<>();
        for (ActorEntity actor : actorList) {
            if (actor.getId() == null || actor.getId().trim().isEmpty()) {
                continue;
            }
            // 生成与SystemUser标签xmi:id一致的映射关系
            String systemUserId = "_SystemUser_" + actor.getId().replace("Actor_", "").trim();
            actorToSystemUserMap.put(actor.getId().trim(), systemUserId);
        }

        // 生成系统用例参与者Profile
        xmlBuilder.append(generateSystemUseCaseActorProfileDefinition(actorList, actorToSystemUserMap));

        // 生成系统用例（业务用例）Profile（传入业务用例列表）
        xmlBuilder.append(generateSystemUseCaseProfileDefinition(useCaseList));

        return xmlBuilder.toString();
    }

    // 生成概念实体定义Package
    private String generateConceptEntityPackage(String sceneId, List<ActorEntity> actorList) {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("    <!-- 概念实体定义Package -->\n");
        xmlBuilder.append("    <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_ConceptEntity\" name=\"ConceptEntity\">\n");
        // 遍历生成实体定义
        for (Entity entity : entities) {
            xmlBuilder.append("      <!-- 概念实体 -->\n");
            xmlBuilder.append("      <packagedElement xmi:type=\"uml:Class\" xmi:id=\"")
                    .append(entity.getUmlEntityId())
                    .append("\" name=\"")
                    .append(escapeXml(entity.getName()))
                    .append("\">\n");

            // // 遍历生成实体中的数据项
            // for (EntityItem item : entity.getItems()) {
            //     xmlBuilder.append("        <ownedAttribute xmi:type=\"uml:Property\" xmi:id=\"\" name=\"\" type=\"uml:String\">\n");
            //     xmlBuilder.append("          <ownedComment xmi:type=\"uml:Comment\" xmi:id=\"\" body=\"\"/>\n");
            //     xmlBuilder.append("        </ownedAttribute>\n");
            // }

            xmlBuilder.append("      </packagedElement>\n");
        }
        xmlBuilder.append("    </packagedElement>\n");
        return xmlBuilder.toString();
    }   
    // 生成系统用户Package（使用缓存的系统用户信息）
    private String generateSystemUserPackage(){
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("    <!-- 系统用户Package -->\n");
        xmlBuilder.append("    <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemUserPackageID\" name=\"SystemUser\">\n");
        xmlBuilder.append("      <!-- 系统用户 -->\n");

        // 直接使用初始化好的systemUsers列表，避免重复查询数据库
        if (systemUsers.isEmpty()) {
            xmlBuilder.append("      <!-- 无可用的系统用户数据 -->\n");
        } else {
            for (SystemUser user : systemUsers) {
                xmlBuilder.append("      <!-- UML Actor表示 -->\n");
                xmlBuilder.append("      <packagedElement xmi:type=\"uml:Actor\" xmi:id=\"")
                        .append(user.getUmlActorId()) // 使用预生成的ID
                        .append("\" name=\"")
                        .append(escapeXml(user.getRoleName())) // 使用缓存的名称
                        .append("\"/>\n");
            }
        }

        xmlBuilder.append("    </packagedElement>\n");
        //System.out.println(xmlBuilder.toString());

        return xmlBuilder.toString();
    }
    /**
     * 生成系统用例Package，使用新服务获取完整数据
     * @param sceneId 场景ID
     */
    private UseCasePackageResult generateSystemUseCasePackage(String sceneId) {
        StringBuilder xmlBuilder = new StringBuilder();
        List<ActorEntity> packageActorList = new ArrayList<>();
        List<UseCaseEntity> packageUseCaseList = new ArrayList<>(); // 当前Package的业务用例
        xmlBuilder.append("    <!-- 系统用例Package -->\n");
        xmlBuilder.append("    <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemUseCasePackageID\" name=\"SystemUseCase\">\n");
    
        try {
            List<UseCaseDiagram> completeDiagrams = useCaseDiagramService.getCompleteList(sceneId);
            if (completeDiagrams == null || completeDiagrams.isEmpty()) {
                xmlBuilder.append("      <!-- 该场景下无可用的用例图 -->\n");
                xmlBuilder.append("    </packagedElement>\n");
                return new UseCasePackageResult(xmlBuilder.toString(), packageActorList, packageUseCaseList);
            }
    
            for (UseCaseDiagram diagram : completeDiagrams) {
                if (diagram.getId() == null || diagram.getId().trim().isEmpty() || 
                    diagram.getDiagramContent() == null || diagram.getDiagramContent().trim().isEmpty()) {
                    continue;
                }
    
                UseCasePackageResult diagramResult = generateUseCaseDiagramPackage(diagram);
                xmlBuilder.append(diagramResult.xmlContent);
                packageActorList.addAll(diagramResult.actorList);
                packageUseCaseList.addAll(diagramResult.useCaseList); // 收集当前图的业务用例
            }
    
        } catch (Exception e) {
            xmlBuilder.append("      <!-- 获取用例图内容失败：").append(escapeXml(e.getMessage())).append(" -->\n");
        }
    
        xmlBuilder.append("    </packagedElement>\n");
        return new UseCasePackageResult(xmlBuilder.toString(), packageActorList, packageUseCaseList);
    }

    /**
     * 生成用例图 Package
     *
     * @param useCaseDiagram 用例图实体（含 draw.io XML 格式的 content 字段）
     * @return 返回用例图 Package 的 XML 字符串
     */
    private UseCasePackageResult generateUseCaseDiagramPackage(UseCaseDiagram useCaseDiagram) {        
        StringBuilder xmlBuilder = new StringBuilder();
        List<ActorEntity> actorList = new ArrayList<>();
        List<UseCaseEntity> useCaseList = new ArrayList<>(); // 当前图解析出的业务用例
        xmlBuilder.append("    <!-- 用例图Package -->\n");
        String diagramName = useCaseDiagram.getName() != null ? useCaseDiagram.getName() : "UseCaseDiagram_" + useCaseDiagram.getId();
        xmlBuilder.append("    <packagedElement xmi:type=\"uml:Package\" xmi:id=\"")
                .append(escapeXml(useCaseDiagram.getId().toString()))
                .append("\" name=\"")
                .append(escapeXml(diagramName))
                .append("\">\n");
    
        String content = useCaseDiagram.getDiagramContent();
        if (content != null && !content.isEmpty()) {
            try {
                Document drawioDoc = parseDrawioXml(content);
                Element rootElement = drawioDoc.getDocumentElement();
                NodeList mxCellList = rootElement.getElementsByTagName("mxCell");
    
                List<AssociationEntity> associationList = new ArrayList<>();
    
                // 解析并填充参与者和业务用例
                for (int i = 0; i < mxCellList.getLength(); i++) {
                    Node node = mxCellList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {
                        Element mxCell = (Element) node;
                        parseMxCellElement(mxCell, actorList, useCaseList, associationList); // 解析到useCaseList
                    }
                }
    
                generateParticipantPackage(actorList, xmlBuilder);
                generateUseCaseXml(useCaseList, associationList, xmlBuilder);
                generateAssociationXml(associationList, actorList, useCaseList, xmlBuilder);
    
            } catch (Exception e) {
                xmlBuilder.append("      <!-- 用例图XML解析失败：").append(escapeXml(e.getMessage())).append(" -->\n");
            }
        } else {
            xmlBuilder.append("      <!-- 用例图content为空 -->\n");
        }
    
        xmlBuilder.append("    </packagedElement>\n");
        return new UseCasePackageResult(xmlBuilder.toString(), actorList, useCaseList); // 返回当前图的业务用例
    }

    /**
     * 生成参与者 Package
     *
     */
    private void generateParticipantPackage(List<ActorEntity> actorList, StringBuilder xmlBuilder) {
        if (actorList.isEmpty()) return;

        xmlBuilder.append("      <!-- 参与者（UML Actor） -->\n");
        for (ActorEntity actor : actorList) {
            xmlBuilder.append("      <packagedElement xmi:type=\"uml:Actor\" ")
                    .append("xmi:id=\"").append(escapeXml(actor.getId())).append("\" ")
                    .append("name=\"").append(actor.getName()).append("\"/>\n");
        }
    }    

    /**
     * 生成用例（UML UseCase）XML片段（区分业务/系统用例）
     */
    private void generateUseCaseXml(List<UseCaseEntity> useCaseList, List<AssociationEntity> associationList, StringBuilder xmlBuilder) {
        if (useCaseList.isEmpty()) {
            return;
        }

        // 生成系统用例的XML的list
        List<UseCaseEntity> systemUseCaseList = useCaseList.stream().filter(uc -> "system".equals(uc.getType())).collect(Collectors.toList());

        // 构建“业务用例→系统用例”的关联映射（依据连接线数据）
        Map<String, List<UseCaseEntity>> businessToSystemMap = new HashMap<>();
        // 筛选“业务用例→系统用例”的关联关系（source=业务用例ID，target=系统用例ID）
        for (AssociationEntity association : associationList) {
            String sourceId = association.getSourceId();
            String targetId = association.getTargetId();
            if (sourceId.startsWith("BusinessUseCases_") && targetId.startsWith("SystemUseCase_")) {
                // 从系统用例列表中匹配目标系统用例
                UseCaseEntity matchedSystem = systemUseCaseList.stream()
                        .filter(uc -> uc.getId().equals(targetId))
                        .findFirst()
                        .orElse(null);
                if (matchedSystem != null) {
                    businessToSystemMap.computeIfAbsent(sourceId, k -> new ArrayList<>()).add(matchedSystem);
                }
            }
        }

        // 生成业务用例XML，并嵌套include标签引用系统用例
        xmlBuilder.append("      <!-- 业务用例（UML UseCase）：包含系统用例 -->\n");
        List<UseCaseEntity> businessUseCaseList = useCaseList.stream()
                .filter(uc -> "business".equals(uc.getType()))
                .collect(Collectors.toList());
        for (UseCaseEntity businessUseCase : businessUseCaseList) {
            String businessId = businessUseCase.getId();
            String businessName = businessUseCase.getName();
            List<UseCaseEntity> relatedSystems = businessToSystemMap.getOrDefault(businessId, new ArrayList<>());

            // 业务用例基础定义（标注“业务用例”构造型）
            xmlBuilder.append("      <packagedElement xmi:type=\"uml:UseCase\" ")
                    .append("xmi:id=\"").append(escapeXml(businessId)).append("\" ")
                    .append("name=\"").append(businessName).append("\">\n");

            // 嵌套include标签（包含关联的系统用例）
            if (relatedSystems.isEmpty()) {
                xmlBuilder.append("        <!-- 该业务用例无关联的系统用例 -->\n");
            } else {
                xmlBuilder.append("        <!-- 包含的系统用例 -->\n");
                for (UseCaseEntity system : relatedSystems) {
                    xmlBuilder.append("        <include xmi:type=\"uml:Include\" ")
                            .append("xmi:id=\"").append(generateUniqueId()).append("\" ") // include关系的唯一ID
                            .append("addition=\"").append(escapeXml(system.getId())).append("\"/>\n");
                }
            }

            // 3.3 闭合业务用例标签
            xmlBuilder.append("      </packagedElement>\n");
        }
    }

    // 生成系统用户Profile定义
    private String generateSystemUserProfileDefinition() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- 系统用户Profile定义 -->\n");

        // 直接使用初始化好的systemUsers列表，避免重复查询数据库
        if (systemUsers.isEmpty()) {
            xmlBuilder.append("      <!-- 无可用的系统用户数据 -->\n");
        } else {
            for (SystemUser user : systemUsers) {
                xmlBuilder.append("  <SystemUserNode:SystemUser xmi:id=\"_SystemUserProfileId_")
                        .append(user.getUmlActorId()) // 使用预生成的ID
                        .append("\" name=\"")
                        .append(escapeXml(user.getRoleName())) // 使用缓存的名称
                        .append("\" base_Actor=\"")
                        .append(user.getUmlActorId()) // 使用预生成的ID
                        .append("\"/>\n");
            }
        }     

        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例参与者 Profile 定义
     * 说明：
     * - xmi:id：本标签的唯一ID（动态生成，确保不重复）
     * - base_Actor：来自参与者的真实ID（如 Actor_工长，关联UML Actor标签的xmi:id）
     * - name：参与者的真实名称（如 工长，与参与者名称保持一致）
     * - associatedSystemUser：关联的SystemUser标签（系统用户）的唯一ID（如 _SystemUser_工长）
     *
     * @param actorList 参与者列表（提供base_Actor和name的数据源）
     * @param actorToSystemUserMap 参与者ID→系统用户ID的映射（提供associatedSystemUser的数据源）
     * @return 返回所有系统用例参与者的Profile定义XML字符串（支持多参与者）
     */
    private String generateSystemUseCaseActorProfileDefinition(List<ActorEntity> actorList,Map<String, String> actorToSystemUserMap) {
        StringBuilder xmlBuilder = new StringBuilder();
        if (actorList.isEmpty() || actorToSystemUserMap.isEmpty()) {
            xmlBuilder.append("  <!-- 无有效参与者数据，不生成系统用例参与者Profile -->\n");
            return xmlBuilder.toString();
        }

        xmlBuilder.append("  <!-- 系统用例参与者Profile定义：关联参与者与系统用户 -->\n");
        // 遍历所有参与者，为每个参与者生成对应的Profile标签
        for (ActorEntity actor : actorList) {
            // 1. 获取当前参与者的核心数据（避免空指针，添加基础校验）
            String actorId = actor.getId();
            String actorName = actor.getName();
            String systemUserId = actorToSystemUserMap.getOrDefault(actorId, ""); // 从映射获取系统用户ID

            // 跳过无效数据（参与者ID/名称为空，或无对应系统用户ID）
            if (actorId == null || actorId.trim().isEmpty() 
                    || actorName == null || actorName.trim().isEmpty()
                    || systemUserId.trim().isEmpty()) {
                xmlBuilder.append("  <!-- 跳过无效参与者：ID=").append(actorId).append("，名称=").append(actorName).append(" -->\n");
                continue;
            }

            // 2. 生成本标签的唯一xmi:id（符合“本标签ID”要求）
            String profileId = generateUniqueId(); // 调用现有工具方法生成唯一ID

            // 3. 拼接XML标签（严格按注释要求填充属性）
            xmlBuilder.append("  <SystemUseCaseNode:SystemUseCaseActor ")
                    // 本标签的唯一ID
                    .append("xmi:id=\"").append(escapeXml(profileId)).append("\" ")
                    // 关联参与者的真实ID（base_Actor来自参与者ID）
                    .append("base_Actor=\"").append(escapeXml(actorId)).append("\" ")
                    // 参与者的真实名称（name来自参与者name）
                    .append("name=\"").append(escapeXml(actorName)).append("\" ")
                    // 关联系统用户的ID（associatedSystemUser来自系统用户标签ID）
                    .append("associatedSystemUser=\"").append(escapeXml(systemUserId)).append("\" ")
                    .append("/>\n"); // 自闭合标签（或显式闭合，根据XML规范选择）
        }

        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例 Profile 定义（实际是业务用例的数据）
     *
     * @param useCaseList 业务用例列表
     * @return 返回系统用例 Profile 定义的 XML 字符串
     */
    private String generateSystemUseCaseProfileDefinition(List<UseCaseEntity> useCaseList) {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- 业务用例Profile定义 -->\n");
        
        // 校验用例列表
        if (useCaseList == null || useCaseList.isEmpty()) {
            xmlBuilder.append("  <!-- 无业务用例数据 -->\n");
            return xmlBuilder.toString();
        }
        
        // 遍历所有业务用例生成XML节点
        for (UseCaseEntity useCase : useCaseList) {
            // 跳过ID或名称为空的无效用例
            if (useCase.getId() == null || useCase.getId().trim().isEmpty() || 
                useCase.getName() == null || useCase.getName().trim().isEmpty()) {
                continue;
            }
            
            // 生成唯一xmi:id（使用用例ID加前缀确保唯一性）
            String xmiId = "systemUseCase_" + useCase.getId().trim();
            // 转义特殊字符避免XML格式错误
            String escapedName = escapeXml(useCase.getName().trim());
            
            xmlBuilder.append("  <SystemUseCaseNode:SystemUseCase ")
                    .append("xmi:id=\"").append(xmiId).append("\" ")
                    .append("name=\"").append(escapedName).append("\" ")
                    .append("type=\"FunctionUseCase\" ")
                    .append("base_UseCase=\"").append(useCase.getId().trim()).append("\"/>\n");
        }
        
        return xmlBuilder.toString();
    }

    // ------------------------------ 内部工具方法 ------------------------------

    /**
     * 解析 draw.io XML 字符串为 DOM Document 对象
     */
    private Document parseDrawioXml(String content) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // 忽略 XML 命名空间（draw.io XML 无复杂命名空间，避免解析干扰）
        factory.setNamespaceAware(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        
        // 将字符串转为输入流解析
        try (InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
            return builder.parse(inputStream);
        }
    }

    /**
     * 解析单个 mxCell 元素，分类提取参与者、用例、关系
     */
    private void parseMxCellElement(Element mxCell, List<ActorEntity> actorList, 
                                    List<UseCaseEntity> useCaseList, List<AssociationEntity> associationList) {
        String id = mxCell.getAttribute("id");
        String type = mxCell.getAttribute("type"); // 元素类型（actor/business_use_case/system_use_case）
        String value = mxCell.getAttribute("value"); // 元素名称（如"工长"、"工序提检申请"）
        String edge = mxCell.getAttribute("edge"); // 是否为连接线（1=是，空=否）
        String source = mxCell.getAttribute("source"); // 关系源节点ID
        String target = mxCell.getAttribute("target"); // 关系目标节点ID
        String style = mxCell.getAttribute("style"); // 样式（辅助判断参与者：含shape=umlActor）

        //System.out.println("xml：type=" + type + "，shape=" + style);
        // 1. 提取参与者（Actor）：type=actor + style含shape=umlActor + ID以Actor_开头
        if ("actor".equals(type) && style.contains("shape=umlActor")) {
            ActorEntity actor = new ActorEntity();
            actor.setId(id);
            actor.setName(escapeXml(value)); // 转义特殊字符（如&、<、>）
            actorList.add(actor);
        }
        // 2. 提取用例（UseCase）：vertex=1（顶点元素，非连接线）+ 类型匹配
        else if ("1".equals(mxCell.getAttribute("vertex"))) {
            if ("business_use_case".equals(type) && id.startsWith("BusinessUseCases_")) {
                addUseCaseToCollection(id, value, "business", useCaseList);
            } else if ("system_use_case".equals(type) && id.startsWith("SystemUseCase_")) {
                addUseCaseToCollection(id, value, "system", useCaseList);
            }
        }
        // 3. 提取关系（Association）：edge=1（连接线）+ 有source和target
        else if ("1".equals(edge) && !source.isEmpty() && !target.isEmpty()) {
            AssociationEntity association = new AssociationEntity();
            association.setId(generateUniqueId()); // 生成关系唯一ID
            association.setSourceId(source);
            association.setTargetId(target);
            associationList.add(association);
        }
    }

    /**
     * 向用例列表添加用例实体（通用方法，避免重复代码）
     */
    private void addUseCaseToCollection(String id, String name, String useCaseType, List<UseCaseEntity> useCaseList) {
        UseCaseEntity useCase = new UseCaseEntity();
        useCase.setId(id);
        useCase.setName(escapeXml(name));
        useCase.setType(useCaseType); // "business"=业务用例，"system"=系统用例
        useCaseList.add(useCase);
    }

    /**
     * 生成关联关系XML：仅保留参与者与业务用例的关系，严格映射drawio原始ID
     * @param associationList 连接线关联关系（含drawio原始ID）
     * @param actorList 参与者列表（用于验证参与者ID）
     * @param useCaseList 用例列表（用于验证业务用例ID）
     * @param xmlBuilder XML构建器
     */
    private void generateAssociationXml(List<AssociationEntity> associationList,
                                        List<ActorEntity> actorList,
                                        List<UseCaseEntity> useCaseList,
                                        StringBuilder xmlBuilder) {
        if (associationList.isEmpty() || actorList.isEmpty() || useCaseList.isEmpty()) {
            return;
        }

        // 1. 构建参与者和业务用例的ID校验集合（快速判断ID是否存在）
        Set<String> actorIdSet = actorList.stream().map(ActorEntity::getId).collect(Collectors.toSet());
        Set<String> businessUseCaseIdSet = useCaseList.stream().filter(uc -> "business".equals(uc.getType())).map(UseCaseEntity::getId).collect(Collectors.toSet());

        xmlBuilder.append("      <!-- 关联关系（UML Association）：参与者与业务用例，基于drawio连接线ID -->\n");

        // 2. 遍历关联关系，筛选有效关系并生成XML
        for (AssociationEntity association : associationList) {
            String connectorId = association.getId(); // drawio连接线原始ID（作为关联主ID）
            String sourceId = association.getSourceId();
            String targetId = association.getTargetId();

            // 2.1 确定参与者ID和业务用例ID（处理正向和反向关联）
            String actorId = null;
            String businessUseCaseId = null;

            // 情况1：source是参与者，target是业务用例
            if (actorIdSet.contains(sourceId) && businessUseCaseIdSet.contains(targetId)) {
                actorId = sourceId;
                businessUseCaseId = targetId;
            }
            // 情况2：source是业务用例，target是参与者（反向关联）
            else if (businessUseCaseIdSet.contains(sourceId) && actorIdSet.contains(targetId)) {
                actorId = targetId;
                businessUseCaseId = sourceId;
            }

            // 跳过非“参与者-业务用例”的关联
            if (actorId == null || businessUseCaseId == null) {
                continue;
            }

            // 关键修复：创建final副本变量（lambda引用副本，而非原变量）
            final String finalActorId = actorId;       // actorId的最终副本
            final String finalBusinessUseCaseId = businessUseCaseId; // businessUseCaseId的最终副本

            // 3. 生成两个端点的唯一ID（ownedEnd.xmi:id）
            String actorEndId = generateUniqueId(); // 参与者端ID（独立唯一）
            String businessEndId = generateUniqueId(); // 业务用例端ID（独立唯一）

            // 4. 生成参与者名称和业务用例名称（用于ownedEnd.name）
            // lambda中引用final副本变量finalActorId，而非原actorId
            String actorName = actorList.stream()
                    .filter(actor -> actor.getId().equals(finalActorId)) // 引用final副本
                    .map(ActorEntity::getName)
                    .findFirst()
                    .orElse("未知参与者");

            // lambda中引用final副本变量finalBusinessUseCaseId，而非原businessUseCaseId
            String businessName = useCaseList.stream()
                    .filter(uc -> uc.getId().equals(finalBusinessUseCaseId) && "business".equals(uc.getType())) // 引用final副本
                    .map(UseCaseEntity::getName)
                    .findFirst()
                    .orElse("未知业务用例");

            // 5. 生成符合格式的XML
            // 外层关联标签：xmi:id使用drawio连接线ID，memberEnd拼接两个端点ID
            xmlBuilder.append("      <packagedElement xmi:type=\"uml:Association\" ")
                    .append("xmi:id=\"").append(escapeXml(connectorId)).append("\" ") // 核心：使用drawio连接线ID
                    .append("memberEnd=\"").append(escapeXml(actorEndId)).append(" ").append(escapeXml(businessEndId)).append("\">\n");

            // 参与者端ownedEnd：type引用参与者原始ID，association绑定连接线ID
            xmlBuilder.append("        <ownedEnd xmi:type=\"uml:Property\" ")
                    .append("xmi:id=\"").append(escapeXml(actorEndId)).append("\" ") // 端点唯一ID
                    .append("name=\"").append(escapeXml(actorName)).append("\" ") // 参与者名称
                    .append("type=\"").append(escapeXml(actorId)).append("\" ") // 引用参与者原始ID（如Actor_工长）
                    .append("association=\"").append(escapeXml(connectorId)).append("\"/>\n"); // 绑定连接线ID

            // 业务用例端ownedEnd：type引用业务用例原始ID，association绑定连接线ID
            xmlBuilder.append("        <ownedEnd xmi:type=\"uml:Property\" ")
                    .append("xmi:id=\"").append(escapeXml(businessEndId)).append("\" ") // 端点唯一ID
                    .append("name=\"").append(escapeXml(businessName)).append("\" ") // 业务用例名称
                    .append("type=\"").append(escapeXml(businessUseCaseId)).append("\" ") // 引用业务用例原始ID（如BusinessUseCases_1）
                    .append("association=\"").append(escapeXml(connectorId)).append("\"/>\n"); // 绑定连接线ID

            // 闭合关联标签
            xmlBuilder.append("      </packagedElement>\n");
        }
    }

    /**
     * 生成唯一ID（参考原Service的generateId逻辑，确保UML元素ID不重复）
     */
    private String generateUniqueId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    /**
     * XML特殊字符转义（避免生成非法XML）
     * 处理：& < > " ' 五种特殊字符
     */
    private String escapeXml(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        return content.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    // ------------------------------ 内部数据实体（存储解析结果） ------------------------------

    /**
     * 参与者（Actor）实体
     */
    private static class ActorEntity {
        private String id; // 对应draw.io的mxCell.id（如Actor_工长）
        private String name; // 参与者名称（如工长）

        // Getter & Setter
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    /**
     * 用例（UseCase）实体
     */
    private static class UseCaseEntity {
        private String id; // 对应draw.io的mxCell.id（如BusinessUseCases_1、SystemUseCase_1）
        private String name; // 用例名称（如工序提检申请、整理提检资料）
        private String type; // 用例类型：business=业务用例，system=系统用例

        // Getter & Setter
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    /**
     * 关系（Association）实体
     */
    private static class AssociationEntity {
        private String id; // 关系唯一ID（自定义生成）
        private String sourceId; // 源节点ID（如Actor_工长、BusinessUseCases_1）
        private String targetId; // 目标节点ID（如BusinessUseCases_1、SystemUseCase_1）

        // Getter & Setter
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getSourceId() { return sourceId; }
        public void setSourceId(String sourceId) { this.sourceId = sourceId; }
        public String getTargetId() { return targetId; }
        public void setTargetId(String targetId) { this.targetId = targetId; }
    }
}