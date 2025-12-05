package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.controller.RoleCaseDiagramController;
import com.sunsheen.mom.design.pojo.dto.TreeNodeDto;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.UseCase;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.RoleService;
import com.sunsheen.mom.design.uml.FragmentIdExtractor;
import com.sunsheen.mom.design.util.DrawioParser;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;


@Component
public class GeneratePackage {

    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;  // 用于生成功能模块

    @Autowired
    private UmlDataRepository umlDataRepository;

    @Autowired
    private RoleCaseDiagramController roleCaseDiagramController;

    @Autowired
    private DrawioParser drawioParser;

    @Autowired
    private RoleService roleService;

    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private FactoryRepository factoryRepository;
    @Resource
    private MajorRepository majorRepository;
    @Autowired
    private SystemRoleModuleRelationRepository systemRoleModuleRelationRepository;

    // 缓存功能模块信息
    static List<FunctionModule> functionModules = new ArrayList<>();

    //relatedModuleId
    String moduleProfileId = null;

    // 缓存系统用户信息
    private List<SystemUser> systemUsers = new ArrayList<>();

    // 需求UML存储缓存
    private Map<String, String> tagIdCache = new HashMap<>();

    // 初始化功能模块数据
    private void initDB_Module(String sceneId) {
        try {
            functionModules.clear();
            // 获取用例图信息，用例图即为模块
            List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findBySceneId(sceneId);
            //System.out.println("用例图数量：" + useCaseDiagramList.size());
            for (UseCaseDiagram useCaseDiagram : useCaseDiagramList) {
                String moduleId = useCaseDiagram.getName() + "_ModuleId";
                String moduleName = useCaseDiagram.getName();
                String diagramContent = useCaseDiagram.getDiagramContent();
                
                // 从diagramContent中解析角色信息
                String roleId = null;
                String roleName = null;
                List<com.sunsheen.mom.design.pojo.entity.drawio.Actor> actors = drawioParser.getActors(diagramContent);
                if (actors != null && !actors.isEmpty()) {
                    // 取第一个角色（如果需要支持多角色，可以修改FunctionModule结构）
                    com.sunsheen.mom.design.pojo.entity.drawio.Actor firstActor = actors.get(0);
                    roleId = firstActor.getId();
                    roleName = firstActor.getName();
                    System.out.println("解析到角色: " + roleName + ", ID: " + roleId);
                }
                
                List<FunctionPoint> functionPointList = new ArrayList<>();
                // 使用通用方法解析派生系统用例
                List<UseCase> derivativeUseCases = drawioParser.parseDerivativeSystemUseCases(useCaseDiagram.getDiagramContent());
                for (UseCase useCase : derivativeUseCases) {
                    functionModules.add(new FunctionModule(useCase.getId(), useCase.getName(),null,null,moduleId));
                }
                List<org.jdom2.Element> derivativeSystemUseCaseList = drawioParser.getDerivativeSystemUseCase(useCaseDiagram.getDiagramContent());
                for (org.jdom2.Element derivativeSystemUseCase : derivativeSystemUseCaseList){
                    String useCaseId = derivativeSystemUseCase.getAttributeValue("id");
                    String useCaseName = derivativeSystemUseCase.getAttributeValue("value");
                    functionPointList.add(new FunctionPoint(useCaseId, useCaseName));
                }
                FunctionModule functionModule = new FunctionModule(moduleId, moduleName, roleName, roleId,null);
                functionModule.setFunctionPoints(functionPointList);
                functionModules.add(functionModule);
            }
        } catch (Exception e) {
            System.out.println("初始化功能模块信息失败:" + e.getMessage());
            e.printStackTrace();
        }
    }

    public String generateFunctionModulePackage(String sceneId) {
        initDB_Module(sceneId);
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("      <!-- 系统功能模块Package -->\n");
        // 1. 生成系统模块图的根Class（系统模块图表示）
        String systemModuleDiagramClassId = "_SystemModuleDiagram_Class";
        xmlBuilder.append(String.format("      <packagedElement xmi:type=\"uml:Package\" xmi:id=\"%s\" name=\"系统模块图\">\n",
                systemModuleDiagramClassId));

        // 2. 生成每个功能模块对应的UML Class（系统模块定义）
        for (FunctionModule module : functionModules) {
            xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Class\" xmi:id=\"%s\" name=\"%s\"/>\n",
                    module.getUmlPackageId(), module.getName()));
        }

        xmlBuilder.append("        <!-- 模块间层级关系的Association -->\n");
        // 3. 生成模块间层级关系的Association（示例：简单层级，实际需根据业务关系调整）
        // 假设存在父模块与子模块的层级关系，这里简化处理为第一个模块是父模块，其余为子模块
        if (functionModules.size() > 1) {
            FunctionModule parentModule = functionModules.get(0);
            for (int i = 1; i < functionModules.size(); i++) {
                FunctionModule childModule = functionModules.get(i);
                String associationId = "_Association_" + parentModule.getId() + "_" + childModule.getId();
                String ownedEnd1Id = "_OwnedEnd_" + childModule.getId() + "_" + parentModule.getId();
                String ownedEnd2Id = "_OwnedEnd_" + parentModule.getId() + "_" + childModule.getId();

                xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Association\" xmi:id=\"%s\" memberEnd=\"%s %s\">\n",
                        associationId, ownedEnd1Id, ownedEnd2Id));
                xmlBuilder.append(String.format("            <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"%s\" name=\"%s\" type=\"%s\" association=\"%s\"/>\n",
                        ownedEnd1Id, childModule.getName(), childModule.getUmlPackageId(), associationId));
                xmlBuilder.append(String.format("            <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"%s\" name=\"%s\" type=\"%s\" association=\"%s\"/>\n",
                        ownedEnd2Id, parentModule.getName(), parentModule.getUmlPackageId(), associationId));
                xmlBuilder.append("        </packagedElement>\n");
            }
        }

        // 4. 生成模块与用例映射的UML Class
        xmlBuilder.append("        <!-- 模块与用例映射 -->\n");
        for (FunctionModule module : functionModules) {
            for (FunctionPoint point : module.getFunctionPoints()) {
                String id = point.getId();
                String s = cleanHtmlTags(id);
                String mappingClassId = "_ModuleUseCaseMapping_" + module.getId() + "_" + s;

                String name = point.getName();
                String s1 = cleanHtmlTags(name);


                xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Class\" xmi:id=\"%s\" name=\"ModuleUseCaseMappingfor%s\"/>\n",
                        mappingClassId, s1));
            }
        }

        // 5. 生成模块与业务边界映射的UML Class（简化：每个模块对应一个边界映射）
        xmlBuilder.append("        <!-- 模块与业务边界映射 -->\n");
        for (FunctionModule module : functionModules) {
            String boundaryMappingClassId = "_ModuleBoundaryMapping_" + module.getId();
            xmlBuilder.append(String.format("        <packagedElement xmi:type=\"uml:Class\" xmi:id=\"%s\" name=\"ModuleBoundaryMappingfor%s\"/>\n",
                    boundaryMappingClassId, module.getName()));
        }

        // 系统模块图关闭标签
        xmlBuilder.append("      </packagedElement>\n");

        return xmlBuilder.toString();
    }

    // 生成系统模块相关的profile定义
    public String generateSystemModuleProfileDefinition(String sceneId) {
        // 通过场景id获取工厂id
        Optional<Scene> sceneOptional = sceneRepository.findById(sceneId);
        Scene scene2 = sceneOptional.get();
        // 通过工厂id获取专业id
        Factory factory = factoryRepository.findById(scene2.getFactoryId()).get();
        // 通过专业id获取工程id
        Major major = majorRepository.findById(factory.getMajorId()).get();
        String projectId = major.getProjectId();
        StringBuilder xmlBuilder = new StringBuilder();

        xmlBuilder.append("  <!-- 系统模块Profile定义 -->\n");
        // 1. 系统模块图Profile（SystemModuleDiagram）
        String systemModuleDiagramClassId = "_SystemAnalyzePackageID";
        String systemModuleDiagramId = "_SystemModuleDiagram_" + UUID.randomUUID().toString().replace("-", "");
        // 收集所有模块的SystemModule Profile id作为modules数组
        List<String> moduleProfileIds = new ArrayList<>();
        // 收集所有层级关系的hasSubModule id作为hierarchy数组
        List<String> hierarchyIds = new ArrayList<>();

        xmlBuilder.append(String.format("<SystemModule:SystemModuleDiagram xmi:id=\"%s\" base_Package=\"%s\" ",
                systemModuleDiagramId, systemModuleDiagramClassId));
        xmlBuilder.append("modules=\"\" hierarchy=\"\" businessScenario=\"默认业务场景\"/>\n");

        // 2. 系统模块Profile（SystemModule）
        Map<String, String> moduleToProfileIdMap = new HashMap<>(); // 模块ID到Profile ID的映射
        Map<String, String> moduleToExecuterMap = new HashMap<>(); // 模块ID到executer的映射
        
        // 第一轮：计算所有模块的executer
        for (FunctionModule module : functionModules) {
            moduleProfileId = "_SystemModule_" + module.getId();
            moduleToProfileIdMap.put(module.getId(), moduleProfileId);
            moduleProfileIds.add(moduleProfileId);

            // 收集可执行角色的Profile id（假设系统用户的umlActorId对应角色Profile id）
            List<String> executerIds = systemUsers.stream()
                    .map(SystemUser::getUmlActorId)
                    .collect(Collectors.toList());
            String executers = String.join(" ", executerIds);
            String roleName = module.getRoleName();

            String executer = null;

            List<Role> allRoles = roleService.getRolesByProjectId(projectId);
            
            // 对于子模块（有part属性的），通过getFunctionPointNodeList查询关联的角色
            if (module.getPart() != null) {
                // 通过part属性找到父模块对应的UseCaseDiagram
                String parentModuleId = module.getPart(); // 父模块ID格式：用例图名称_ModuleId
                // 找到父模块对应的UseCaseDiagram
                List<UseCaseDiagram> useCaseDiagramList = useCaseDiagramRepository.findBySceneId(sceneId);
                UseCaseDiagram targetDiagram = null;
                for (UseCaseDiagram diagram : useCaseDiagramList) {
                    String diagramModuleId = diagram.getName() + "_ModuleId";
                    if (diagramModuleId.equals(parentModuleId)) {
                        targetDiagram = diagram;
                        break;
                    }
                }
                
                if (targetDiagram != null) {
                    // 遍历所有角色，查询哪些角色勾选了当前子模块
                    List<String> executerList = new ArrayList<>();
                    for (Role role : allRoles) {
                        // 调用getFunctionPointNodeList获取该角色可执行的功能点
                        List<TreeNodeDto> functionPoints = roleCaseDiagramController.getFunctionPointNodeList(
                                role.getId().intValue(), 
                                targetDiagram.getId(), 
                                targetDiagram.getDiagramContent());
                        // 检查当前子模块是否在该角色的权限列表中（通过名称匹配）
                        for (TreeNodeDto funcPoint : functionPoints) {
                            String funcPointName = cleanHtmlTags(funcPoint.getName());
                            String moduleName = cleanHtmlTags(module.getName());
                            if (funcPointName != null && funcPointName.equals(moduleName) && funcPoint.getChecked()) {
                                executerList.add("_SystemUser_" + role.getId());
                                break;
                            }
                        }
                    }
                    if (!executerList.isEmpty()) {
                        executer = String.join(" ", executerList);
                    }
                }
            } else {
                // 父模块使用原有的roleName匹配逻辑
                for (Role role1 : allRoles) {
                    if (role1.getName().equals(roleName)){
                        executer = "_SystemUser_" + role1.getId();
                    }
                }
            }
            moduleToExecuterMap.put(module.getId(), executer);
        }
        
        // 第二轮：检查父模块，如果所有子模块的executer都为null，则父模块的executer也设为null
        for (FunctionModule module : functionModules) {
            // 只处理父模块（没有part属性的）
            if (module.getPart() == null) {
                // 查找该父模块的所有子模块
                List<FunctionModule> childModules = functionModules.stream()
                        .filter(m -> module.getId().equals(m.getPart()))
                        .collect(Collectors.toList());
                
                // 如果有子模块，检查子模块的executer是否都为null
                if (!childModules.isEmpty()) {
                    boolean allChildExecuterNull = childModules.stream()
                            .allMatch(child -> moduleToExecuterMap.get(child.getId()) == null);
                    if (allChildExecuterNull) {
                        // 所有子模块的executer都为null，则父模块的executer也设为null
                        moduleToExecuterMap.put(module.getId(), null);
                    }
                }
            }
        }
        
        // 第三轮：生成XML，将null转为""
        for (FunctionModule module : functionModules) {
            String currentModuleProfileId = moduleToProfileIdMap.get(module.getId());
            boolean isFunction = !module.getFunctionPoints().isEmpty();
            String executer = moduleToExecuterMap.get(module.getId());
            // 将null转为空字符串
            if (executer == null) {
                executer = "";
            }
            
            xmlBuilder.append(String.format("  <SystemModule:SystemModule xmi:id=\"%s\" base_Class=\"%s\" ",
                    currentModuleProfileId, module.getUmlPackageId()));
            xmlBuilder.append(String.format("name=\"%s\" ",module.getName()));
            // 暂时没有模块描述，先注释掉
            // xmlBuilder.append(String.format("description=\"%s\" ",module.getDescription()));
            xmlBuilder.append(String.format("executer=\"%s\" isfunction=\"%s\"/>\n",
                    executer, isFunction));
        }

        // 3. 模块层级关系Profile（hasSubModule）
        if (functionModules.size() > 1) {
            //FunctionModule parentModule = functionModules.get(0);
            //String parentProfileId = moduleToProfileIdMap.get(parentModule.getId());
            for (int i = 0; i < functionModules.size(); i++) {
                FunctionModule parentModule = functionModules.get(i);
                // 查找具有part属性的子模块（part指向父模块的id）
                List<FunctionModule> childModules = functionModules.stream()
                        .filter(m -> parentModule.getId().equals(m.getPart()))
                        .collect(Collectors.toList());
                
                // 为每个子模块生成单独的hasSubModule标签
                for (FunctionModule childModule : childModules) {
                    String parentId = parentModule.getId();
                    String childId = childModule.getId();
                    String associationId = "_Association_" + parentId + "_" + childId;
                    String hasSubModuleId = "_hasSubModule_" + parentId + "_" + childId;
                    hierarchyIds.add(hasSubModuleId);
                    
                    xmlBuilder.append(String.format("  <SystemModuleRelationships:hasSubModule xmi:id=\"%s\" superModule=\"%s\" subModule=\"%s\" base_Association=\"%s\"/>\n",
                            hasSubModuleId, "_SystemModule_"+parentId, "_SystemModule_"+childId, associationId));
                }
            }
        }

        // 4. 模块与用例映射Profile（ModuleUseCaseMapping）
        // 根据用例名称找到对应的子模块，使用子模块的Profile ID作为module属性
        for (FunctionModule module : functionModules) {
            for (FunctionPoint point : module.getFunctionPoints()) {
                String mappingClassId = "_ModuleUseCaseMapping_" + module.getId() + "_" + point.getId();
                String mappingId = "_ModuleUseCaseMapping_" + UUID.randomUUID().toString().replace("-", "");
                // 用例的Profile id
                String useCaseId = "_SystemUseCase_" + point.getId();
                String s = cleanHtmlTags(useCaseId);
                String s1 = cleanHtmlTags(mappingClassId);
                
                // 根据用例名称查找对应的子模块（名称匹配）
                String targetModuleProfileId = null;
                String pointName = cleanHtmlTags(point.getName());
                for (FunctionModule childModule : functionModules) {
                    String childModuleName = cleanHtmlTags(childModule.getName());
                    // 如果子模块名称与用例名称匹配，并且该子模块属于当前父模块
                    if (childModuleName.equals(pointName) && module.getId().equals(childModule.getPart())) {
                        targetModuleProfileId = moduleToProfileIdMap.get(childModule.getId());
                        break;
                    }
                }
                
                // 如果找不到对应的子模块，使用父模块的Profile ID作为默认值
                if (targetModuleProfileId == null) {
                    targetModuleProfileId = moduleToProfileIdMap.get(module.getId());
                }
                
                xmlBuilder.append(String.format("  <ModuleAndUseCaseRefinement:ModuleUseCaseMapping xmi:id=\"%s\" usecase=\"%s\" module=\"%s\" base_Class=\"%s\"/>\n",
                        mappingId, s, targetModuleProfileId, s1));
            }
        }

        // 5. 模块与业务边界映射Profile（ModuleBoundaryMapping）
        for (FunctionModule module : functionModules) {
            String moduleProfileId = moduleToProfileIdMap.get(module.getId());
            String boundaryMappingClassId = "_ModuleBoundaryMapping_" + module.getId();
            String boundaryMappingId = "_ModuleBoundaryMapping_" + UUID.randomUUID().toString().replace("-", "");
            // 假设业务边界的Profile id为模块关联的边界ID（实际需关联真实边界ID）
            String boundaryId = "_Boundary_" + module.getId();
            String relatedBusinessScenarioId = getBusinessBoundaryIdFromRequirementUML(); // 获取BusinessBoundary的ID
            //xmlBuilder.append(String.format("  <ModuleAndUseCaseRefinement:ModuleBoundaryMapping xmi:id=\"%s\" base_Class=\"%s\" module=\"%s\" boundary=\"%s\"/>\n",
            //        boundaryMappingId, boundaryMappingClassId, moduleProfileId, relatedBusinessScenarioId));
        }
        String relatedBusinessScenarioId = getBusinessBoundaryIdFromRequirementUML(); // 获取BusinessBoundary的ID
        // 更新系统模块图的modules和hierarchy属性（需要重新构建该标签，因为依赖子元素）
        // 这里采用替换方式处理，实际可优化为一次性构建
        String modulesStr = String.join(" ", moduleProfileIds);
        String hierarchyStr = String.join(" ", hierarchyIds);
        UmlData umlData1 = umlDataRepository.findFirstBySceneId(sceneId);
        String s3 = null;
        if (umlData1 != null){
            String content = umlData1.getContent();
            s3 = FragmentIdExtractor.extractBusinessBoundaryNodeId(content);
        }
        //String updatedDiagramTag = String.format("  <SystemModule:SystemModuleDiagram xmi:id=\"%s\" base_Class=\"%s\" name=\"%s\" modules=\"%s\" hierarchy=\"%s\" businessScenario=\"默认业务场景\"/>\n",
        //        systemModuleDiagramId, systemModuleDiagramClassId,modulesStr, modulesStr, hierarchyStr);
        String updatedDiagramTag = String.format("  <SystemModule:SystemModuleDiagram xmi:id=\"%s\" base_Package=\"%s\" name=\"%s\" modules=\"%s\" hierarchy=\"%s\" businessScenario=\"%s\"/>\n",
                systemModuleDiagramId, systemModuleDiagramClassId,scene2.getName(), modulesStr, hierarchyStr,s3);
        return xmlBuilder.toString().replaceFirst("<SystemModule:SystemModuleDiagram.*?>", updatedDiagramTag);
    }



    // 功能模块结构，一个模块包含多个功能点
    static class FunctionModule {
        private String id;                        // 模块ID（关联用例图ID，确保唯一）
        private String name;                   // 模块名称（关联用例图名称）
        private List<FunctionPoint> functionPoints = new ArrayList<>(); // 功能点列表
        private String umlPackageId;           // 预生成UML模块ID（全局唯一）
        private String roleId;
        private String roleName;
        private String part;

        // 构造函数：初始化UML唯一ID（格式统一：_Module_+模块ID）
        public FunctionModule(String id, String name,String roleName,String roleId,String part) {
            this.id = id;
            this.part = part;
            this.name = name;
            this.roleId = roleId;
            this.roleName = roleName;
            this.umlPackageId = "_Module_" + id; // 预生成UML ID，避免重复
        }

        // 补全Setter：允许设置功能点列表
        public void setFunctionPoints(List<FunctionPoint> functionPoints) {
            this.functionPoints = functionPoints;
        }

        // Getter方法（新增umlPackageId获取）
        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public List<FunctionPoint> getFunctionPoints() {
            return functionPoints;
        }

        public String getUmlPackageId() {
            return umlPackageId;
        } // 对外提供UML ID

        public String getRoleId() {
            return roleId;
        }
        public String getRoleName() {
            return roleName;
        }
        public String getPart() {
            return part;
        }

    }

    private static class FunctionPoint {
        private String id;
        private String name;

        public FunctionPoint(String id, String name) {
            this.id = id;
            this.name = name;
        }

        // Getter方法
        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

    }

    private String cleanHtmlTags(String htmlStr) {
        if (htmlStr == null || htmlStr.isEmpty()) {
            return htmlStr;
        }
        // 使用正则表达式移除所有HTML标签
        return htmlStr.replaceAll("<[^>]*>", "");
    }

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
        public int getRoleId() {
            return roleId;
        }

        public String getRoleName() {
            return roleName;
        }

        public String getUmlActorId() {
            return umlActorId;
        }
    }

    /**
     * 从需求UML中获取BusinessBoundaryNode:BusinessBoundary标签的xmi:id
     * @return BusinessBoundary的xmi:id，如果未找到则返回空字符串
     */
    private String getBusinessBoundaryIdFromRequirementUML() {
        String id = getIdByTagNameAndName("BusinessBoundaryNode:BusinessBoundary", "");
        return id != null ? id : "";
    }

    public String getIdByTagNameAndName(String tagName, String name) {
        String key = tagName + ":" + name;
        return tagIdCache.get(key);
    }
}
