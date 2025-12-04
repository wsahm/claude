package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.BusinessObjectService;
import com.sunsheen.mom.design.service.RoleService;
import com.sunsheen.mom.design.uml.FragmentIdExtractor;
import com.sunsheen.mom.design.uml.MxGraphToUmlConverter;
import com.sunsheen.mom.design.uml.SystemInteractionRuleGenerator;
import com.sunsheen.mom.design.util.Xtjh;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.sunsheen.mom.design.uml.MxGraphToUmlConverter.s1;

@Component
public class GenerateSystem {

    @Autowired
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;

    @Autowired
    private RoleService roleService;

    @Autowired
    private BusinessObjectService businessObjectService;

    @Autowired
    private UmlDataRepository umlDataRepository;

    @Autowired
    private SceneUnitRepository sceneUnitRepository;

    @Autowired
    private BusinessUseCaseRepository businessUseCaseRepository;

    @Resource
    private SystemInteractiveTimeDiagramRepository systemInteractiveTimeDiagramRepository;

    // 生成ID的辅助方法
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    String middleLifelineId = "_Lifeline_MiddleService_" + generateId();
    String backendLifelineId = "_Lifeline_BackendService_" + generateId();
    String messageId = "_Message_" + generateId();
    // 缓存系统用户信息
    private List<SystemUser> systemUsers = new ArrayList<>();
    // 生成系统交互图（UML Package）
    String interactionId = "_SystemInteraction_" + generateId();
    public String generateSystemInteractionPackage(String confirmUseCaseId,String sceneId) {
        // 1. 获取系统用例确认信息
        SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByid(confirmUseCaseId);
        if (confirmSystemUseCase == null) {
            throw new IllegalArgumentException("系统用例确认信息不存在: " + confirmUseCaseId);
        }

        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("      <!-- 系统交互图Package -->\n");
        // 2. 系统交互根包
        xmlBuilder.append("      <packagedElement xmi:type=\"uml:Package\" xmi:id=\"_SystemInteractionPackage\" name=\"SystemInteraction\">\n");

        // 3. 系统交互图（Interaction）

        xmlBuilder.append("        <packagedElement xmi:type=\"uml:Interaction\" xmi:id=\"").append(interactionId)
                .append("\" name=\"").append(confirmSystemUseCase.getName()).append("交互图\">\n");

        // 4. 提取业务信息
        String role = confirmSystemUseCase.getRole();
        String systemUsecaseName = confirmSystemUseCase.getName();
        String tbObjectName = confirmSystemUseCase.getObject();
        List<String> opSteps = extractOperationSteps(confirmSystemUseCase.getMain(), role);

        // 5. 生成所有交互对象的Lifeline
        List<LifelineInfo> lifelineInfos = generateLifelines(xmlBuilder, role, systemUsecaseName, tbObjectName);

        // 收集所有lifeline的xmi:id值作为systemInteractIds
        List<String> systemInteractIds = new ArrayList<>();
        for (LifelineInfo lifelineInfo : lifelineInfos) {
            systemInteractIds.add(lifelineInfo.id);
        }

        // 6. 生成消息及事件片段（基于实际业务步骤）
        generateMessagesAndEvents(xmlBuilder, lifelineInfos, opSteps, systemUsecaseName, tbObjectName);

        // 7. 生成组合片段（根据业务流程可能的分支）
        //generateCombinedFragments(xmlBuilder, lifelineInfos);

        // 8. 生成执行规约（对应完整的系统交互流程）
        //generateExecutionSpecifications(xmlBuilder, lifelineInfos);
//查询数据
        //根据场景id查询场景单元
        List<SceneUnit> sceneUnits = sceneUnitRepository.findBySceneId(sceneId);
        //场景单元的id集合
        List<String> sceneUnitIds = sceneUnits.stream().map(SceneUnit::getId).collect(Collectors.toList());
        //根据场景单元查询business_use_case的code
        List<BusinessUseCase> bySceneUnitIdIn = businessUseCaseRepository.findBySceneUnitIdIn(sceneUnitIds);
        //根据code去查询system_use_case_confirm
        List<SystemUseCaseConfirm> systemUseCaseConfirms = systemUseCaseConfirmRepository.findByCodeIn(bySceneUnitIdIn.stream().map(BusinessUseCase::getCode).collect(Collectors.toList()));
        //根据systemUseCaseConfirms的ID去查询system_interactive_time_diagram
        MxGraphToUmlConverter.operandList.clear();
//        for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
//            String systemUseCaseId = systemUseCaseConfirm.getId();
//            SystemInteractiveTimeDiagram systemInteractiveTimeDiagrams = systemInteractiveTimeDiagramRepository.findBySystemUseCaseId(systemUseCaseId);
//            if (systemInteractiveTimeDiagrams == null) {
//                continue;
//            }
//            String content = systemInteractiveTimeDiagrams.getContent();
//            //系统交互组合片段
//            String mxCells = MxGraphToUmlConverter.convertToUmlTags(content);
//            xmlBuilder.append(mxCells);
//        }
        xmlBuilder.append("        </packagedElement>\n");
        xmlBuilder.append("      </packagedElement>\n");


        return xmlBuilder.toString();
    }
    String entityLifelineId = "_Lifeline_Entity_" + generateId();
    String s5 = null;
    // 生成系统交互Profile定义
    public String generateSystemInteractionProfileDefinition(String confirmUseCaseId,String projectId,String sceneId) {
        systemUsers.clear();
        List<Role> roleS = roleService.getRolesByProjectId(projectId);
        if (!roleS.isEmpty()){
            for (Role role1 : roleS) {
                SystemUser user = new SystemUser(role1.getId(), role1.getName());
                systemUsers.add(user);
            }
        }

        // 1. 获取系统用例确认信息
        SystemUseCaseConfirm confirmSystemUseCase = systemUseCaseConfirmRepository.findByItemId(confirmUseCaseId);
        if (confirmSystemUseCase == null) {
            throw new IllegalArgumentException("系统用例确认信息不存在: " + confirmUseCaseId);
        }

        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("  <!-- 系统交互Profile定义 -->\n");
        String role = confirmSystemUseCase.getRole();
        String systemUsecaseName = confirmSystemUseCase.getName();
        String tbObjectName = confirmSystemUseCase.getObject();
        List<String> opSteps = extractOperationSteps(confirmSystemUseCase.getMain(), role);

        // 收集Profile IDs
        List<String> systemInteractionObjects = new ArrayList<>();
        List<String> interactionMessages = new ArrayList<>();

        // 2. 生成用户对象Profile
        String userLifelineId = "_Lifeline_User_" + generateId();
        String userProfileId = "_Profile_User_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:User xmi:id=\"").append(userProfileId).append("\" ");
        xmlBuilder.append("name=\"").append(role).append("\" ");
        xmlBuilder.append("base_Lifeline=\"").append(userLifelineId).append("\" ");
        if(role != null){
            for (SystemUser user : systemUsers) {
                if (role.equals(user.getRoleName())){
                    xmlBuilder.append("associatedSystemUser=\"").append(user.getUmlActorId()).append("\"/>\n");
                }
            }
        }else {
            xmlBuilder.append("associatedSystemUser=\"").append("").append("\"/>\n");
        }
        systemInteractionObjects.add(userProfileId);

        // 3. 生成UI页面Profile
        String uiPageLifelineId = "_Lifeline_UIPage_" + generateId();
        String uiPageProfileId = "_Profile_UIPage_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:UIPage xmi:id=\"").append(uiPageProfileId).append("\" ");
        String s = cleanHtmlTags(systemUsecaseName);
        xmlBuilder.append("name=\"").append(s).append("页面\" ");
        xmlBuilder.append("base_Lifeline=\"").append(uiPageLifelineId).append("\" ");
        xmlBuilder.append("associatedPage=\"").append(getAssociatedPageId(systemUsecaseName)).append("\" ");
        xmlBuilder.append("associatedComponent=\"").append(getAssociatedComponentId(systemUsecaseName)).append("\"/>\n");
        systemInteractionObjects.add(uiPageProfileId);

        // 4. 生成实体对象Profile
        List<BusinessObject> objects = businessObjectService.findByProjectId(projectId);
        List<GenerateConceptEntityPackage.Entity> entities = objects.stream().map(entity -> new GenerateConceptEntityPackage.Entity(entity.getId(), entity.getName())).collect(Collectors.toList());
        String entityProfileId = "_Profile_Entity_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:EntityObject xmi:id=\"").append(entityProfileId).append("\" ");
        xmlBuilder.append("name=\"").append(tbObjectName).append("\" ");
        xmlBuilder.append("base_Lifeline=\"").append(entityLifelineId).append("\" ");
        xmlBuilder.append("keywords=\"").append(extractKeywords(tbObjectName)).append("\" ");

        xmlBuilder.append("associatedEntity=\"").append(escapeXml(entities.get(0).getProfileId())).append("\"/>\n");

        //xmlBuilder.append("associatedEntity=\"").append(getAssociatedEntityId(tbObjectName)).append("\"/>\n");
        systemInteractionObjects.add(entityProfileId);

        // 5. 生成中台服务Profile
        //String middleServiceLifelineId = "_Lifeline_MiddleService_" + generateId(); // 删除未使用的变量
        String middleServiceProfileId = "_Profile_MiddleService_" + generateId(); // 新增middle service profile ID
        xmlBuilder.append("  <SystemInteractObject:MiddlePlatformService xmi:id=\"").append(middleServiceProfileId).append("\" ");
        String s1 = cleanHtmlTags(systemUsecaseName);
        xmlBuilder.append("name=\"").append(s1).append("-中台服务\" base_Lifeline=\"").append(middleLifelineId).append("\" ");
        xmlBuilder.append("displayName=\"").append(s1).append("中台服务\"/>\n");
        systemInteractionObjects.add(middleServiceProfileId);

        // 6. 生成后台服务Profile
        //String backendServiceLifelineId = "_Lifeline_BackendService_" + generateId(); // 删除未使用的变量
        String backendServiceProfileId = "_Profile_BackendService_" + generateId();
        xmlBuilder.append("  <SystemInteractObject:BackendService xmi:id=\"").append(backendServiceProfileId).append("\" ");
        String s2 = cleanHtmlTags(systemUsecaseName);
        xmlBuilder.append("name=\"").append(s2).append("-后台服务\" base_Lifeline=\"").append(backendLifelineId).append("\" ");
        xmlBuilder.append("displayName=\"").append(s2).append("后台服务\"/>\n");
        systemInteractionObjects.add(backendServiceProfileId);

        // 7. 生成系统交互消息Profile（基于实际业务步骤）
        interactionMessages.addAll(generateInteractionMessageProfiles(xmlBuilder, userProfileId, uiPageProfileId,
                middleServiceProfileId, backendServiceProfileId,
                entityProfileId, opSteps, systemUsecaseName, tbObjectName, messageIds));

        // 8. 生成组合片段Profile
        generateCombinedFragmentProfiles(xmlBuilder,sceneId);

        // 9. 生成系统交互图Profile定义 (SystemInteractionDiagram)
        String diagramId = "_SystemInteractionDiagram_" + generateId();
        
        // 收集systemInteractionCombinedFragments - 从 MxGraphToUmlConverter 获取
        List<String> combinedFragmentIds = new ArrayList<>(MxGraphToUmlConverter.operandList);
        String systemInteractionCombinedFragmentsStr = String.join(" ", combinedFragmentIds);
        
        // 收集systemInteracts - 用户交互Profile的ID（如果有的话）
        List<String> systemInteractIds = new ArrayList<>();
        // 目前没有生成SystemInteractionControl:SystemInteract标签，设置为空
        String systemInteractsStr = String.join(" ", systemInteractIds);
        
        // 获取relatedModule - 通过businessUseCaseId查询，避免code为空的问题
        String businessUseCaseId = confirmSystemUseCase.getBusinessUseCaseId();
        BusinessUseCase businessUseCase = null;
        if (businessUseCaseId != null && !businessUseCaseId.isEmpty()) {
            Optional<BusinessUseCase> optionalBusinessUseCase = businessUseCaseRepository.findById(businessUseCaseId);
            businessUseCase = optionalBusinessUseCase.orElse(null);
        }
        // 如果byId查不到，尝试通过code查询
        if (businessUseCase == null) {
            String code = confirmSystemUseCase.getCode();
            if (code != null && !code.isEmpty()) {
                businessUseCase = businessUseCaseRepository.findByCode(code);
            }
        }
        
        String sceneUnitName = "";
        if (businessUseCase != null) {
            String sceneUnitId = businessUseCase.getSceneUnitId();
            if (sceneUnitId != null && !sceneUnitId.isEmpty()) {
                Optional<SceneUnit> byId = sceneUnitRepository.findById(sceneUnitId);
                SceneUnit sceneUnit = byId.orElse(null);
                sceneUnitName = sceneUnit != null ? sceneUnit.getName() : "";
            }
        }
        String moduleId = null;
        List<GeneratePackage.FunctionModule> functionModules = GeneratePackage.functionModules;
        for (GeneratePackage.FunctionModule functionModule : functionModules) {
            String part = functionModule.getPart();
            String name1 = functionModule.getName();
            if (sceneUnitName.equals(part) || systemUsecaseName.equals(name1)){
                moduleId = functionModule.getId();
            }
        }
        
        // 获取belongedScenario
        UmlData umlData1 = umlDataRepository.findBySceneId(sceneId);
        String belongedScenarioId = "";
        if (umlData1 != null) {
            belongedScenarioId = FragmentIdExtractor.extractBusinessBoundaryNodeId(umlData1.getContent());
        }
        
        // 从 Xtjh 的映射中获取正确的 interactionId，建立与 UML Interaction 的关联关系
        String baseInteractionId = Xtjh.itemIdToInteractionIdMap.get(confirmUseCaseId);
        if (baseInteractionId == null || baseInteractionId.isEmpty()) {
            // 如果没有找到映射，使用默认的 interactionId
            baseInteractionId = interactionId;
        }
        
        // 生成标签
        xmlBuilder.append("  <SystemInteractionDiagram:SystemInteractionDiagram xmi:id=\"").append(diagramId).append("\" ");
        xmlBuilder.append("name=\"").append(cleanHtmlTags(systemUsecaseName)).append("交互图\" ");
        xmlBuilder.append("base_Interaction=\"").append(baseInteractionId).append("\" ");
        xmlBuilder.append("systemInteractionObjects=\"").append(String.join(" ", systemInteractionObjects)).append("\" ");
        xmlBuilder.append("interactionMessages=\"").append(String.join(" ", interactionMessages)).append("\" ");
        xmlBuilder.append("systemInteractionCombinedFragments=\"").append(systemInteractionCombinedFragmentsStr).append("\" ");
        xmlBuilder.append("systemInteracts=\"").append(systemInteractsStr).append("\" ");
        xmlBuilder.append("relatedModule=\"").append("_SystemModule_" + moduleId).append("\" ");
        xmlBuilder.append("belongedScenario=\"").append(belongedScenarioId != null ? belongedScenarioId : "").append("\" ");
        xmlBuilder.append("/>\n");
        return xmlBuilder.toString();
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

    // 生成组合片段Profile
    private void generateCombinedFragmentProfiles(StringBuilder xmlBuilder,String sceneId) {
        //查询数据
        //根据场景id查询场景单元
        List<SceneUnit> sceneUnits = sceneUnitRepository.findBySceneId(sceneId);
        //场景单元的id集合
        List<String> sceneUnitIds = sceneUnits.stream().map(SceneUnit::getId).collect(Collectors.toList());
        //根据场景单元查询business_use_case的code
        List<BusinessUseCase> bySceneUnitIdIn = businessUseCaseRepository.findBySceneUnitIdIn(sceneUnitIds);
        //根据code去查询system_use_case_confirm
        List<SystemUseCaseConfirm> systemUseCaseConfirms = systemUseCaseConfirmRepository.findByCodeIn(bySceneUnitIdIn.stream().map(BusinessUseCase::getCode).collect(Collectors.toList()));
        //根据systemUseCaseConfirms的ID去查询system_interactive_time_diagram
        //MxGraphToUmlConverter.operandList.clear();
        for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
            String systemUseCaseId = systemUseCaseConfirm.getId();
            SystemInteractiveTimeDiagram systemInteractiveTimeDiagrams = systemInteractiveTimeDiagramRepository.findBySystemUseCaseId(systemUseCaseId);
            if (systemInteractiveTimeDiagrams == null) {
                continue;
            }
            String content = systemInteractiveTimeDiagrams.getContent();

            //String mxCells = MxGraphToUmlConverter.convertToUmlTags(content);
            //xmlBuilder.append(mxCells);
            //System.out.println(systemInteractiveTimeDiagrams);
            //生成系统交互操作
            //String s = FragmentIdExtractor.extractFragmentIds(mxCells);
            //String strings = FragmentIdExtractor.extractInteractionOperandId(mxCells);
            //s5 = FragmentIdExtractor.extractSystemInteractionCombinedFragmentId(mxCells);
            //String maps = SystemInteractionRuleGenerator.generateSystemInteractionRules(content,s,strings);
            //xmlBuilder.append(maps);
            //String s2 = FragmentIdExtractor.extractXmiIds(maps);
            // 添加Profile部分 - 修正：添加缺失的空格和引号

        }






//        List<String> combinedFragmentProfileIds = new ArrayList<>();
//
//        // 生成组合片段Profile (示例实现)
//        String combinedFragmentProfileId = "_SystemInteractionCombinedFragment_" + generateId();
//        String combinedFragmentId = "_CombinedFragment_" + generateId(); // 对应的UML CombinedFragment ID
//        List<String> operandIds = new ArrayList<>();
//
//        // 生成操作数(operand)的示例ID
//        String operandId1 = "_SystemInteractionOperand_" + generateId();
//        String operandId2 = "_SystemInteractionOperand_" + generateId();
//        operandIds.add(operandId1);
//        operandIds.add(operandId2);
//
//        // 生成SystemInteractionOperand Profile示例
//        xmlBuilder.append("  <SystemInteractionControl:SystemInteractionOperand xmi:id=\"")
//                .append(operandId1).append("\" name=\"主要流程\"/>\n");
//        xmlBuilder.append("  <SystemInteractionControl:SystemInteractionOperand xmi:id=\"")
//                .append(operandId2).append("\" name=\"异常处理\"/>\n");
//
//        // 生成组合片段Profile
//        xmlBuilder.append("  <SystemInteractionControl:SystemInteractionCombinedFragment xmi:id=\"")
//                .append(combinedFragmentProfileId).append("\" base_CombinedFragment=\"")
//                .append(combinedFragmentId).append("\" systemInteractOperand=\"")
//                .append(String.join(" ", operandIds)).append("\"/>\n");
//
//        combinedFragmentProfileIds.add(combinedFragmentProfileId);
//
//        return combinedFragmentProfileIds;
    }

    // 存储所有消息ID，用于后续生成执行规约
    List<String> messageIds = new ArrayList<>();

    /**
     * 提取操作步骤
     *
     * @param funcSteps 功能步骤字符串
     * @param role      角色名称
     * @return 提取后的操作步骤列表
     */
    private List<String> extractOperationSteps(String funcSteps, String role) {
        List<String> opSteps = new ArrayList<>();
        if (funcSteps == null || funcSteps.isEmpty()) {
            return opSteps;
        }

        // 使用正则表达式提取步骤（如：1.xx。 2.xx。）
//        String regex = "(?<=\\d+\\.).*?(?=。)";
        String regex = "\\d+\\.(.*?)。";  // 捕获组 (.*?) 表示非贪婪匹配
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(funcSteps);

        while (matcher.find()) {
            String step = matcher.group();
            // 移除步骤中的角色名称
            if (role != null && !role.isEmpty()) {
                step = step.replaceFirst(role, "").trim();
            }
            opSteps.add(step);
        }

        return opSteps;
    }

    // 系统交互数据结构
    //辅助类：存储Lifeline信息
    private static class LifelineInfo {
        String id;
        String name;
        String type; // user, entity, middleService, backendService, uiPage
        List<String> coveredBy = new ArrayList<>();

        LifelineInfo(String id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
        }
    }

    // 辅助方法：获取关联的实体ID
    private String getAssociatedEntityId(String entityName) {
        // 添加空值检查和默认值处理
        if (entityName == null || entityName.trim().isEmpty()) {
            return "";
        }
        // 实际实现中应从数据库或缓存中查询
        return "_Entity_" + entityName.trim().hashCode();
    }


    /**
     * 生成系统交互消息Profile，基于实际消息流程
     */
    private List<String> generateInteractionMessageProfiles(StringBuilder xmlBuilder, String userProfileId,
                                                            String uiPageProfileId, String middleServiceProfileId,
                                                            String backendServiceProfileId, String entityProfileId,
                                                            List<String> opSteps, String systemUsecaseName, String tbObjectName,
                                                            List<String> messageIds) {
        List<String> messageProfileIds = new ArrayList<>();
        int sequence = 1;
        String preMessageId = "";
        int messageIndex = 0;

        // 1. 生成用户到UI页面的消息Profile（基于操作步骤）
        for (String opStep : opSteps) {
            String messageProfileId = "_Profile_Message_" + generateId();
            messageProfileIds.add(messageProfileId);
            // 从messageIds列表中获取对应的base_Message
            String baseMessage = messageIndex < messageIds.size() ? messageIds.get(messageIndex) : "";

            xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(messageProfileId).append("\" ");
            xmlBuilder.append("source=\"").append(userProfileId).append("\" target=\"").append(uiPageProfileId).append("\" ");
            xmlBuilder.append("base_Message=\"").append(baseMessage).append("\" sequence=\"").append(sequence).append("\" ");
            xmlBuilder.append("messageType=\"userInteract\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

            preMessageId = messageProfileId;
            sequence++;
            messageIndex++;
        }

        // 2. UI页面到中台服务的消息Profile
        String ui2middleMsgProfileId = "_Profile_Message_" + generateId();
        messageProfileIds.add(ui2middleMsgProfileId);
        String baseMessage2 = messageIndex < messageIds.size() ? messageIds.get(messageIndex) : "";
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(ui2middleMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(uiPageProfileId).append("\" target=\"").append(middleServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(baseMessage2).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"page2middleRequest\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = ui2middleMsgProfileId;
        sequence++;
        messageIndex++;

        // 3. 中台服务到后台服务的消息Profile
        String middle2backendMsgProfileId = "_Profile_Message_" + generateId();
        messageProfileIds.add(middle2backendMsgProfileId);
        String baseMessage3 = messageIndex < messageIds.size() ? messageIds.get(messageIndex) : "";
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(middle2backendMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(middleServiceProfileId).append("\" target=\"").append(backendServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(baseMessage3).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"middle2backendRequest\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = middle2backendMsgProfileId;
        sequence++;
        messageIndex++;

        // 4. 后台服务到实体的消息Profile
        String backend2entityMsgProfileId = "_Profile_Message_" + generateId();
        messageProfileIds.add(backend2entityMsgProfileId);
        String baseMessage4 = messageIndex < messageIds.size() ? messageIds.get(messageIndex) : "";
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(backend2entityMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(backendServiceProfileId).append("\" target=\"").append(entityProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(baseMessage4).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"backend2entityRequest\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = backend2entityMsgProfileId;
        sequence++;
        messageIndex++;

        // 5. 实体到后台服务的返回消息Profile
        String entity2backendMsgProfileId = "_Profile_Message_" + generateId();
        messageProfileIds.add(entity2backendMsgProfileId);
        String baseMessage5 = messageIndex < messageIds.size() ? messageIds.get(messageIndex) : "";
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(entity2backendMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(entityProfileId).append("\" target=\"").append(backendServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(baseMessage5).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"entity2backendReply\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = entity2backendMsgProfileId;
        sequence++;
        messageIndex++;

        // 6. 后台服务到中台服务的返回消息Profile
        String backend2middleMsgProfileId = "_Profile_Message_" + generateId();
        messageProfileIds.add(backend2middleMsgProfileId);
        String baseMessage6 = messageIndex < messageIds.size() ? messageIds.get(messageIndex) : "";
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(backend2middleMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(backendServiceProfileId).append("\" target=\"").append(middleServiceProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(baseMessage6).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"backend2middleReply\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        preMessageId = backend2middleMsgProfileId;
        sequence++;
        messageIndex++;

        // 7. 中台服务到UI页面的返回消息Profile
        String middle2uiMsgProfileId = "_Profile_Message_" + generateId();
        messageProfileIds.add(middle2uiMsgProfileId);
        String baseMessage7 = messageIndex < messageIds.size() ? messageIds.get(messageIndex) : "";
        xmlBuilder.append("  <SystemInteractTransition:SystemInteractionMessage xmi:id=\"").append(middle2uiMsgProfileId).append("\" ");
        xmlBuilder.append("source=\"").append(middleServiceProfileId).append("\" target=\"").append(uiPageProfileId).append("\" ");
        xmlBuilder.append("base_Message=\"").append(baseMessage7).append("\" sequence=\"").append(sequence).append("\" ");
        xmlBuilder.append("messageType=\"middle2pageReply\" preMessage=\"").append(preMessageId).append("\" postMessage=\"\"/>\n");

        return messageProfileIds;
    }


    // 辅助方法：提取实体关键字
    private String extractKeywords(String entityName) {
        // 添加空值检查和安全性处理
        if (entityName == null) {
            return "";
        }
        // 去除首尾空格后再判断
        entityName = entityName.trim();
        if (entityName.isEmpty()) {
            return "";
        }
        // 实际实现中可能需要更复杂的逻辑
        String[] parts = entityName.split(" ");
        return parts.length > 0 ? parts[0] : entityName;
    }

    // 辅助方法：获取关联的组件ID
    private String getAssociatedComponentId(String usecaseName) {
        // 实际实现中应从数据库或缓存中查询
        return "_UIComponent_" + usecaseName.hashCode();
    }

    private String cleanHtmlTags(String htmlStr) {
        if (htmlStr == null || htmlStr.isEmpty()) {
            return htmlStr;
        }
        // 使用正则表达式移除所有HTML标签
        return htmlStr.replaceAll("<[^>]*>", "");
    }

    // 辅助方法：获取关联的页面ID
    private String getAssociatedPageId(String usecaseName) {
        // 实际实现中应从数据库或缓存中查询
        return "_UIPage_" + usecaseName.hashCode();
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
     * 生成所有交互对象的Lifeline，基于实际业务角色和用例
     */
    private List<LifelineInfo> generateLifelines(StringBuilder xmlBuilder, String role,
                                                                     String systemUsecaseName, String tbObjectName) {
        List<LifelineInfo> lifelines = new ArrayList<>();

        // 1. 用户Lifeline
        String userLifelineId = "_Lifeline_User_" + generateId();
        LifelineInfo userInfo = new LifelineInfo(userLifelineId, role, "user");
        lifelines.add(userInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(userLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(role).append("\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", userInfo.coveredBy)).append("\"/>\n");

        // 2. UI页面Lifeline
        String uiPageLifelineId = "_Lifeline_UIPage_" + generateId();
        LifelineInfo uiPageInfo = new LifelineInfo(uiPageLifelineId, systemUsecaseName + "页面", "uiPage");
        lifelines.add(uiPageInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(uiPageLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(systemUsecaseName).append("页面\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", uiPageInfo.coveredBy)).append("\"/>\n");

        // 3. 中台服务Lifeline

        LifelineInfo middleInfo = new LifelineInfo(middleLifelineId, systemUsecaseName + "-中台服务", "middleService");
        lifelines.add(middleInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(middleLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(systemUsecaseName).append("-中台服务\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", middleInfo.coveredBy)).append("\"/>\n");

        // 4. 后台服务Lifeline

        LifelineInfo backendInfo = new LifelineInfo(backendLifelineId, systemUsecaseName + "-后台服务", "backendService");
        lifelines.add(backendInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(backendLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(systemUsecaseName).append("-后台服务\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", backendInfo.coveredBy)).append("\"/>\n");

        // 5. 实体对象Lifeline
        //String entityLifelineId = "_Lifeline_Entity_" + generateId();
        LifelineInfo entityInfo = new LifelineInfo(entityLifelineId, tbObjectName + "-实体", "entity");
        lifelines.add(entityInfo);
        xmlBuilder.append("            <lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"").append(entityLifelineId).append("\" ");
        xmlBuilder.append("name=\"").append(tbObjectName).append("-实体\" coveredBy=\"");
        xmlBuilder.append(String.join(" ", entityInfo.coveredBy)).append("\"/>\n");

        return lifelines;
    }

    /**
     * 生成消息及事件片段，基于实际业务流程步骤
     */
    private void generateMessagesAndEvents(StringBuilder xmlBuilder, List<LifelineInfo> lifelines,
                                           List<String> opSteps, String systemUsecaseName, String tbObjectName) {
        // 获取各参与者的Lifeline
        LifelineInfo userLifeline = lifelines.stream().filter(l -> "user".equals(l.type)).findFirst().orElse(null);
        LifelineInfo uiPageLifeline = lifelines.stream().filter(l -> "uiPage".equals(l.type)).findFirst().orElse(null);
        LifelineInfo middleLifeline = lifelines.stream().filter(l -> "middleService".equals(l.type)).findFirst().orElse(null);
        LifelineInfo backendLifeline = lifelines.stream().filter(l -> "backendService".equals(l.type)).findFirst().orElse(null);
        LifelineInfo entityLifeline = lifelines.stream().filter(l -> "entity".equals(l.type)).findFirst().orElse(null);

        if (userLifeline == null || uiPageLifeline == null || middleLifeline == null ||
                backendLifeline == null || entityLifeline == null) {
            throw new IllegalStateException("无法找到必要的Lifeline信息");
        }



        // 1. 生成用户到UI页面的消息（基于操作步骤）
        int stepNumber = 1;
        for (String opStep : opSteps) {
            String sendEventId = "_SendEvent_" + generateId();
            String receiveEventId = "_ReceiveEvent_" + generateId();

            messageIds.add(messageId);

            // 发送事件片段
            xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(sendEventId).append("\" ");
            xmlBuilder.append("name=\"步骤").append(stepNumber).append("发送\" covered=\"").append(userLifeline.id).append("\" message=\"").append(messageId).append("\"/>\n");

            // 接收事件片段
            xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(receiveEventId).append("\" ");
            xmlBuilder.append("name=\"步骤").append(stepNumber).append("接收\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(messageId).append("\"/>\n");

            // 消息定义
            xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(messageId).append("\" ");
            xmlBuilder.append("name=\"").append(opStep).append("\" sendEvent=\"").append(sendEventId).append("\" receiveEvent=\"").append(receiveEventId).append("\"/>\n");

            // 更新coveredBy
            userLifeline.coveredBy.add(sendEventId);
            uiPageLifeline.coveredBy.add(receiveEventId);

            stepNumber++;
        }

        // 2. UI页面到中台服务的消息
        String ui2middleSendId = "_SendEvent_" + generateId();
        String ui2middleReceiveId = "_ReceiveEvent_" + generateId();
        String ui2middleMsgId = "_Message_" + generateId();
        messageIds.add(ui2middleMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(ui2middleSendId).append("\" ");
        xmlBuilder.append("name=\"调用页面逻辑发送\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(ui2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(ui2middleReceiveId).append("\" ");
        xmlBuilder.append("name=\"调用页面逻辑接收\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(ui2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(ui2middleMsgId).append("\" ");
        xmlBuilder.append("name=\"调用").append(systemUsecaseName).append("页面逻辑\" sendEvent=\"").append(ui2middleSendId).append("\" receiveEvent=\"").append(ui2middleReceiveId).append("\"/>\n");

        uiPageLifeline.coveredBy.add(ui2middleSendId);
        middleLifeline.coveredBy.add(ui2middleReceiveId);

        // 3. 中台服务到后台服务的消息
        String middle2backendSendId = "_SendEvent_" + generateId();
        String middle2backendReceiveId = "_ReceiveEvent_" + generateId();
        String middle2backendMsgId = "_Message_" + generateId();
        messageIds.add(middle2backendMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2backendSendId).append("\" ");
        xmlBuilder.append("name=\"调用业务逻辑发送\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(middle2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2backendReceiveId).append("\" ");
        xmlBuilder.append("name=\"调用业务逻辑接收\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(middle2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(middle2backendMsgId).append("\" ");
        xmlBuilder.append("name=\"调用").append(systemUsecaseName).append("业务逻辑\" sendEvent=\"").append(middle2backendSendId).append("\" receiveEvent=\"").append(middle2backendReceiveId).append("\"/>\n");

        middleLifeline.coveredBy.add(middle2backendSendId);
        backendLifeline.coveredBy.add(middle2backendReceiveId);

        // 4. 后台服务到实体的消息
        String backend2entitySendId = "_SendEvent_" + generateId();
        String backend2entityReceiveId = "_ReceiveEvent_" + generateId();
        String backend2entityMsgId = "_Message_" + generateId();
        messageIds.add(backend2entityMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2entitySendId).append("\" ");
        xmlBuilder.append("name=\"调用实体发送\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(backend2entityMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2entityReceiveId).append("\" ");
        xmlBuilder.append("name=\"调用实体接收\" covered=\"").append(entityLifeline.id).append("\" message=\"").append(backend2entityMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(backend2entityMsgId).append("\" ");
        xmlBuilder.append("name=\"调用").append(tbObjectName).append("\" sendEvent=\"").append(backend2entitySendId).append("\" receiveEvent=\"").append(backend2entityReceiveId).append("\"/>\n");

        backendLifeline.coveredBy.add(backend2entitySendId);
        entityLifeline.coveredBy.add(backend2entityReceiveId);

        // 5. 实体到后台服务的返回消息
        String entity2backendSendId = "_SendEvent_" + generateId();
        String entity2backendReceiveId = "_ReceiveEvent_" + generateId();
        String entity2backendMsgId = "_Message_" + generateId();
        messageIds.add(entity2backendMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(entity2backendSendId).append("\" ");
        xmlBuilder.append("name=\"返回实体数据发送\" covered=\"").append(entityLifeline.id).append("\" message=\"").append(entity2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(entity2backendReceiveId).append("\" ");
        xmlBuilder.append("name=\"返回实体数据接收\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(entity2backendMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(entity2backendMsgId).append("\" ");
        xmlBuilder.append("name=\"返回").append(tbObjectName).append("数据\" sendEvent=\"").append(entity2backendSendId).append("\" receiveEvent=\"").append(entity2backendReceiveId).append("\"/>\n");

        entityLifeline.coveredBy.add(entity2backendSendId);
        backendLifeline.coveredBy.add(entity2backendReceiveId);

        // 6. 后台服务到中台服务的返回消息
        String backend2middleSendId = "_SendEvent_" + generateId();
        String backend2middleReceiveId = "_ReceiveEvent_" + generateId();
        String backend2middleMsgId = "_Message_" + generateId();
        messageIds.add(backend2middleMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2middleSendId).append("\" ");
        xmlBuilder.append("name=\"返回业务数据发送\" covered=\"").append(backendLifeline.id).append("\" message=\"").append(backend2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(backend2middleReceiveId).append("\" ");
        xmlBuilder.append("name=\"返回业务数据接收\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(backend2middleMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(backend2middleMsgId).append("\" ");
        xmlBuilder.append("name=\"返回").append(tbObjectName).append("数据\" sendEvent=\"").append(backend2middleSendId).append("\" receiveEvent=\"").append(backend2middleReceiveId).append("\"/>\n");

        backendLifeline.coveredBy.add(backend2middleSendId);
        middleLifeline.coveredBy.add(backend2middleReceiveId);

        // 7. 中台服务到UI页面的返回消息
        String middle2uiSendId = "_SendEvent_" + generateId();
        String middle2uiReceiveId = "_ReceiveEvent_" + generateId();
        String middle2uiMsgId = "_Message_" + generateId();
        messageIds.add(middle2uiMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2uiSendId).append("\" ");
        xmlBuilder.append("name=\"返回页面数据发送\" covered=\"").append(middleLifeline.id).append("\" message=\"").append(middle2uiMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(middle2uiReceiveId).append("\" ");
        xmlBuilder.append("name=\"返回页面数据接收\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(middle2uiMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(middle2uiMsgId).append("\" ");
        xmlBuilder.append("name=\"返回").append(tbObjectName).append("数据\" sendEvent=\"").append(middle2uiSendId).append("\" receiveEvent=\"").append(middle2uiReceiveId).append("\"/>\n");

        middleLifeline.coveredBy.add(middle2uiSendId);
        uiPageLifeline.coveredBy.add(middle2uiReceiveId);

        // 8. UI页面显示数据
        String uiSelfSendId = "_SendEvent_" + generateId();
        String uiSelfReceiveId = "_ReceiveEvent_" + generateId();
        String uiSelfMsgId = "_Message_" + generateId();
        messageIds.add(uiSelfMsgId);

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(uiSelfSendId).append("\" ");
        xmlBuilder.append("name=\"显示数据发送\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(uiSelfMsgId).append("\"/>\n");

        xmlBuilder.append("            <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"").append(uiSelfReceiveId).append("\" ");
        xmlBuilder.append("name=\"显示数据接收\" covered=\"").append(uiPageLifeline.id).append("\" message=\"").append(uiSelfMsgId).append("\"/>\n");

        xmlBuilder.append("            <message xmi:type=\"uml:Message\" xmi:id=\"").append(uiSelfMsgId).append("\" ");
        xmlBuilder.append("name=\"显示").append(tbObjectName).append("信息\" sendEvent=\"").append(uiSelfSendId).append("\" receiveEvent=\"").append(uiSelfReceiveId).append("\"/>\n");

        uiPageLifeline.coveredBy.add(uiSelfSendId);
        uiPageLifeline.coveredBy.add(uiSelfReceiveId);
    }


}
