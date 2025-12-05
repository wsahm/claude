package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.RoleService;
import com.sunsheen.mom.design.service.XmlModelService;
import com.sunsheen.mom.design.uml.FragmentIdExtractor;
import com.sunsheen.mom.design.uml.MxGraphToUmlConverter;
import com.sunsheen.mom.design.util.DrawioParser;
import com.sunsheen.mom.design.util.Xtjh;
import jakarta.annotation.Resource;
import org.apache.poi.hssf.record.DVALRecord;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class XmlServiceImpl implements XmlModelService {
    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;

    @Autowired
    private DrawioParser drawioParser;

    @Autowired
    private SceneUnitRepository sceneUnitRepository;

    @Autowired
    private SjlfxPackage sjlfxPackage;

    @Autowired
    private BusinessUseCaseRepository businessUseCaseRepository;

    @Autowired
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;

    @Autowired
    private RoleService roleService;

    @Autowired
    private GeneratePackage generatePackage;
    @Autowired
    private GenerateSystem generateSystem;

    @Autowired
    private FlowDiagramServiceImpl flowDiagramService;

    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private FactoryRepository factoryRepository;
    @Resource
    private MajorRepository majorRepository;
    @Autowired
    private FlowDiagramTotalRepository flowDiagramTotalRepository;
    @Autowired
    private FlowDiagramRepository flowDiagramRepository;
    @Autowired
    private GenerateConceptEntityPackage generateConceptEntityPackage;
    @Autowired
    private UmlDataRepository umlDataRepository;
    @Autowired
    private Xtjh xtjh;
    // 生成ID的辅助方法
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }
    public String generateXmlModel() {
        return "";
    }
    public String generateUmlModel(String sceneId) throws XPathExpressionException, ParserConfigurationException, IOException, SAXException {
        StringBuilder xmlBuilder = new StringBuilder();
        StringBuilder stringBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<xmi:XMI xmlns:xmi=\"http://www.omg.org/spec/XMI/20131001\" xmlns:BusinessBoundaryNode=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8\" xmlns:BusinessDataflowDiagram=\"http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9\" xmlns:BusinessFlowDiagram=\"http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9\" xmlns:BusinessObjectNode=\"http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0\" xmlns:BusinessRoleNode=\"http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0\" xmlns:BusinessScenarioNode=\"http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioRelationships=\"http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioUnitNode=\"http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2\" xmlns:BusinessStateMachineNode=\"http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0\" xmlns:BusinessStateMachineRefinement=\"http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0\" xmlns:BusinessUseCaseNode=\"http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2\" xmlns:DataflowOneFlow=\"http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2\" xmlns:DataflowOneNode=\"http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2\" xmlns:EnterpriseNode=\"http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9\" xmlns:Entity=\"http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1\" xmlns:EntityObjectRefinement=\"http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1\" xmlns:EntityRelationships=\"http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1\" xmlns:ModuleAndUseCaseRefinement=\"http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9\" xmlns:ProcessNode=\"http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5\" xmlns:RoleAndUserRefinement=\"http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0\" xmlns:SystemAndBusinessUseCaseRefinement=\"http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3\" xmlns:SystemInteractObject=\"http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9\" xmlns:SystemInteractTransition=\"http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionControl=\"http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionDiagram=\"http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9\" xmlns:SystemModule=\"http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9\" xmlns:SystemModuleRelationships=\"http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9\" xmlns:SystemUseCaseNode=\"http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3\" xmlns:SystemUseCaseRelationships=\"http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3\" xmlns:SystemUserNode=\"http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0\" xmlns:ecore=\"http://www.eclipse.org/emf/2002/Ecore\" xmlns:uml=\"http://www.omg.org/spec/UML/20131001\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmi:version=\"20131001\" xsi:schemaLocation=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkZYbWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78b4bWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78VIbWEfCie9CaiW1dww http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3qs0Sy8EfCfD_nfswUzEA http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3rT5iy8EfCfD_nfswUzEA http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm4qYIcHEfCNePBS8L8VqA http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm54gIcHEfCNePBS8L8VqA http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkfobWEfCie9CaiW1dww http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXPC7LEfCqVsKRFCaAbg http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXVS7LEfCqVsKRFCaAbg http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2 /MOMRequirementProfile/BusinessUseCase.profile.uml#_iab3AHKgEfCiz768AhFuug http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1W3YbWEfCie9CaiW1dww http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1WtIbWEfCie9CaiW1dww http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Q0A00YbWEfCie9CaiW1dww http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRUXkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRcHkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVT4YHkREfCuaYjIgUJ1VA http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbLIcWEfCGfp6h1B-Tzw http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5 ../MOMRequirementProfile/ProcessAnalyze.profile.uml#_qNyMxIcTEfCGfp6h1B-Tzw http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvSS7UEfCRDeTnjAkHVQ http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQcnIcNEfCUvbg0rhJtzg http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTc8IcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdGIcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdNocqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdXocqEfCPMIyI_oAOag http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BaipIcWEfCGfp6h1B-Tzw http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbIYcWEfCGfp6h1B-Tzw http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVOAUIcNEfCUvbg0rhJtzg http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQckYcNEfCUvbg0rhJtzg http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvLC7UEfCRDeTnjAkHVQ\">\n");
        xmlBuilder.append("    <uml:Model xmi:id=\"_model\" name=\"SampleModel\">\n");

        // 查询系统用例列表
        List<UseCaseDiagram> allBySceneId = useCaseDiagramRepository.findAllBySceneId(sceneId);
        //查询场景单元列表
        List<SceneUnit> sceneUnits = sceneUnitRepository.findBySceneId(sceneId);
        //场景单元的id集合
        ArrayList<String> sceneUnitIds = new ArrayList<>();
        //确认系统用例
        List<SystemUseCaseConfirm> systemUseCaseConfirms = new ArrayList<>();
        List<SystemUseCaseConfirm> systemUseCaseConfirmsv2 = new ArrayList<>();
        List<SystemUser> systemUsers = new ArrayList<>();
        String umlUseCase = null;

        //查询场景单元的id集合
        if (!sceneUnits.isEmpty()){
            for (SceneUnit sceneUnit : sceneUnits) {
                sceneUnitIds.add(sceneUnit.getId());
            }
        }

        //完善系统用例的数据
        List<BusinessUseCase> businessUseCaseList = new ArrayList<>();
        if (!sceneUnitIds.isEmpty()){
            businessUseCaseList = businessUseCaseRepository.findBySceneUnitIdIn(sceneUnitIds);
        }
        if (!businessUseCaseList.isEmpty()){
            for (BusinessUseCase businessUseCase : businessUseCaseList) {
                String name = businessUseCase.getName();
                // 去掉name里面的换行符
                if (name != null) {
                    name = name.replace("\n", "").replace("\r", "");
                    businessUseCase.setName(name);
                }
            }
        }
        JHList.clear();
        List<UseCaseDiagram> allBySceneId1 = useCaseDiagramRepository.findAllBySceneId(sceneId);
        if (!allBySceneId1.isEmpty()){
            for (UseCaseDiagram useCaseDiagram : allBySceneId1) {
                String name = useCaseDiagram.getName();
                String diagramContent = useCaseDiagram.getDiagramContent();
                List<org.jdom2.Element> derivativeSystemUseCase = drawioParser.getDerivativeSystemUseCase(diagramContent);
                if (derivativeSystemUseCase != null){
                    for (org.jdom2.Element element : derivativeSystemUseCase) {
                        String value = element.getAttributeValue("value");
                        String id = element.getAttributeValue("id");
                        // 可以同时记录到 JHList 中供后续使用
                        JH jh = new JH();
                        jh.setId(id);
                        jh.setName(value);
                        jh.setBase_UseCase(id);
                        jh.setTuName(name);
                        JHList.add(jh);
                    }
                }
            }
        }
        // 通过场景id获取工厂id
        Optional<Scene> sceneOptional = sceneRepository.findById(sceneId);
        if (sceneOptional.isEmpty()) {

        }
        Scene scene2 = sceneOptional.get();
        // 通过工厂id获取专业id
        Factory factory = factoryRepository.findById(scene2.getFactoryId()).get();
        // 通过专业id获取工程id
        Major major = majorRepository.findById(factory.getMajorId()).get();
        String projectId = major.getProjectId();

        List<Role> role = roleService.getRolesByProjectId(projectId);
        //生成系统用户Package
        //<packagedElement xmi:type="uml:Actor" xmi:id="_ucedUMaNEe-AKMMoUTzQMA" name="计划员"/>
        xmlBuilder.append("      <!-- 系统用户Package -->\n");
        systemUsers.clear();
        if (!role.isEmpty()){
            for (Role role1 : role) {
                xmlBuilder.append("            <packagedElement xmi:type=\"uml:Actor\" xmi:id=\"")
                        .append("_Role_" + role1.getId())
                        .append("\" name=\"")
                        .append(role1.getName())
                        .append("\"/>\n");
                SystemUser user = new SystemUser(role1.getId(), role1.getName());
                systemUsers.add(user);
            }
        }

        // 生成系统用例
        if(!allBySceneId.isEmpty()){
            xmlBuilder.append("      <!-- 系统用例图Package -->\n");
            for (UseCaseDiagram useCaseDiagram : allBySceneId) {
                //创建系统用例主体的Package标签
                xmlBuilder.append("        <packagedElement xmi:type=\"uml:Package\" xmi:id=\"")
                        .append(useCaseDiagram.getId())
                        .append("\" name=\"")
                        .append(useCaseDiagram.getName())
                        .append("\">\n");
                xmlBuilder.append("      <!-- 参与者Package -->\n");
                if (!sceneUnits.isEmpty()){
                    for (SceneUnit sceneUnit : sceneUnits) {
                        if (sceneUnit.getName().equals(useCaseDiagram.getName())){
                            String userRole = sceneUnit.getUserRole();
                            //生成参与者的Package标签
                            //<packagedElement xmi:type="uml:Actor" xmi:id="_pa1S8MaOEe-AKMMoUTzQMA" name="计划员"/>
                            if (userRole != null && !userRole.isEmpty()) {
                                xmlBuilder.append("            <packagedElement xmi:type=\"uml:Actor\" xmi:id=\"")
                                        .append(sceneUnit.getId()+"Actor")
                                        .append("\" name=\"")
                                        .append(userRole)
                                        .append("\"/>\n");
                            }
                        }
                    }
                }
                xmlBuilder.append("      <!-- 系统用例Package -->\n");
                // 处理匹配的业务用例
//                if (!businessUseCaseList.isEmpty()){
//                    for (BusinessUseCase businessUseCase : businessUseCaseList) {
//                        String businessUseCaseName = businessUseCase.getName();
//                        // 判断条件：只有当businessUseCaseName等于useCaseDiagram.getName()时才继续处理
//                        if (businessUseCaseName != null && businessUseCaseName.equals(useCaseDiagram.getName())) {
//                            //用业务用例id查询确认用例：system_use_case_confirm
//                            systemUseCaseConfirms = systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
//                            if (!systemUseCaseConfirms.isEmpty()){
//                                for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
//                                    //创建确认系统用例的Package标签
//                                    xmlBuilder.append("            <packagedElement xmi:type=\"uml:UseCase\" xmi:id=\"")
//                                            .append(systemUseCaseConfirm.getId())
//                                            .append("\" name=\"")
//                                            .append(systemUseCaseConfirm.getName())
//                                            .append("\"/>\n");
//                                }
//                            }
//                        }
//                    }
//                }
                //根据场景id查询出所有的系统用例
                String diagramContent1 = useCaseDiagram.getDiagramContent();
                List<org.jdom2.Element> derivativeSystemUseCase = drawioParser.getDerivativeSystemUseCase(diagramContent1);
                if (derivativeSystemUseCase != null){
                    for (org.jdom2.Element element : derivativeSystemUseCase) {
                        String value = element.getAttributeValue("value");
                        umlUseCase = element.getAttributeValue("id");
                        //创建确认系统用例的Package标签
                        xmlBuilder.append("            <packagedElement xmi:type=\"uml:UseCase\" xmi:id=\"")
                                .append(umlUseCase)
                                .append("\" name=\"")
                                .append(value)
                                .append("\"/>\n");
                        SystemUseCaseConfirm systemUseCaseConfirms1 = new SystemUseCaseConfirm();
                        systemUseCaseConfirms1.setName(value);
                        systemUseCaseConfirms1.setId(umlUseCase);
                        systemUseCaseConfirms.add(systemUseCaseConfirms1);
                        systemUseCaseConfirmsv2.add(systemUseCaseConfirms1);
                    }
                }
                //生成参与者与确认系统用例的Association标签对
                //<packagedElement xmi:type="uml:Association" xmi:id="_XbaDgMaPEe-jR_wgJuOUKA" memberEnd="_XbmQwMaPEe-jR_wgJuOUKA _Xbm30MaPEe-jR_wgJuOUKA">
                //  <ownedEnd xmi:type="uml:Property" xmi:id="_XbmQwMaPEe-jR_wgJuOUKA" name="计划编制" type="_t6fVIMaOEe-AKMMoUTzQMA" association="_XbaDgMaPEe-jR_wgJuOUKA"/>
                //  <ownedEnd xmi:type="uml:Property" xmi:id="_Xbm30MaPEe-jR_wgJuOUKA" name="计划员" type="_pa1S8MaOEe-AKMMoUTzQMA" association="_XbaDgMaPEe-jR_wgJuOUKA"/>
                //</packagedElement>
                //这个标签对里面的ownedEnd为系统参与者的数据和确认系统用例的数据。然后外面这个大的标签memberEnd的值为里面ownedEnd标签的xmi:id，用空格分隔
                // 生成参与者与确认系统用例的Association标签对
                xmlBuilder.append("      <!-- 系统用例关系：association关系Package -->\n");
                associationList.clear();
                if (!sceneUnits.isEmpty() && !businessUseCaseList.isEmpty()) {
                    for (SceneUnit sceneUnit : sceneUnits) {
                        if (sceneUnit.getName().equals(useCaseDiagram.getName())) {
                            String userRole = sceneUnit.getUserRole();
                            if (userRole != null && !userRole.isEmpty()) {
                                // 查找匹配的业务用例
                                for (BusinessUseCase businessUseCase : businessUseCaseList) {
                                    if (businessUseCase.getName() != null &&
                                            businessUseCase.getName().equals(useCaseDiagram.getName())) {
                                        List<SystemUseCaseConfirm> byCode = systemUseCaseConfirmRepository.findByCode(businessUseCase.getCode());
                                        //systemUseCaseConfirms.addAll(byCode);

                                        if (!derivativeSystemUseCase.isEmpty()) {
                                            for (org.jdom2.Element element : derivativeSystemUseCase) {
                                                String value = element.getAttributeValue("value");
                                                String id = element.getAttributeValue("id");
                                                // 生成Association标签
                                                String associationId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";
                                                String actorProfileId = "_SystemUseCaseActor_" + sceneUnit.getId(); // 参与者Profile ID
                                                String usecaseProfileId = "_SystemUseCase_" + id;

                                                // 保存关联信息供后续生成Profile使用
                                                associationInfoList.add(new AssociationInfo(associationId, actorProfileId, usecaseProfileId, associationId));

                                                // 生成两个ownedEnd的ID
                                                String useCaseOwnedEndId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";
                                                String actorOwnedEndId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";

                                                // 生成Association标签
                                                xmlBuilder.append("            <packagedElement xmi:type=\"uml:Association\" xmi:id=\"")
                                                        .append(associationId)
                                                        .append("\" memberEnd=\"")
                                                        .append(useCaseOwnedEndId)
                                                        .append(" ")
                                                        .append(actorOwnedEndId)
                                                        .append("\">\n");

                                                // 为系统用例生成ownedEnd
                                                xmlBuilder.append("                <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"")
                                                        .append(useCaseOwnedEndId)
                                                        .append("\" name=\"")
                                                        .append(value)
                                                        .append("\" type=\"")
                                                        .append(id)
                                                        .append("\" association=\"")
                                                        .append(associationId)
                                                        .append("\"/>\n");

                                                Association useCaseAssociation = new Association();
                                                useCaseAssociation.setId(useCaseOwnedEndId);
                                                useCaseAssociation.setAssociation(associationId);
                                                useCaseAssociation.setType(id);
                                                useCaseAssociation.setXmitype("uml:Property");
                                                useCaseAssociation.setName(value);
                                                associationList.add(useCaseAssociation);

                                                // 为参与者生成ownedEnd
                                                xmlBuilder.append("                <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"")
                                                        .append(actorOwnedEndId)
                                                        .append("\" name=\"")
                                                        .append(userRole)
                                                        .append("\" type=\"")
                                                        .append(sceneUnit.getId()+"Actor")
                                                        .append("\" association=\"")
                                                        .append(associationId)
                                                        .append("\"/>\n");

                                                xmlBuilder.append("            </packagedElement>\n");

                                                Association actorAssociation = new Association();
                                                actorAssociation.setId(actorOwnedEndId);
                                                actorAssociation.setAssociation(associationId);
                                                actorAssociation.setType(sceneUnit.getId());
                                                actorAssociation.setXmitype("uml:Property");
                                                actorAssociation.setName(userRole);
                                                associationList.add(actorAssociation);
                                            }
                                        }


                                        if (!systemUseCaseConfirms.isEmpty()) {
                                            // 为每个系统用例和参与者生成单独的Association
                                            for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {

                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                //系统用例与业务用例精化关系（8.18更新）
                //<packagedElement xmi:type="uml:Class" xmi:id="_tMYAAMaQEe-jR_wgJuOUKA" name="UseCaseMappingfor计划编制"/>
                //name为所有systemUseCaseConfirms的name
                xmlBuilder.append("      <!-- 系统用例与业务用例精化关系（8.18更新）Package -->\n");
                if (systemUseCaseConfirms != null){
                    for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {

                        xmlBuilder.append("            <packagedElement xmi:type=\"uml:Class\" xmi:id=\"")
                                .append(systemUseCaseConfirm.getId()+"JH")
                                .append("\" name=\"UseCaseMappingfor")
                                .append(systemUseCaseConfirm.getName())
                                .append("\"/>\n");
                    }
                    // 保存一份副本供后面生成SystemInteractionDiagram使用
                    List<SystemUseCaseConfirm> systemUseCaseConfirmsCopy = new ArrayList<>(systemUseCaseConfirms);
                    systemUseCaseConfirms.clear();
                    systemUseCaseConfirms.addAll(systemUseCaseConfirmsCopy);
                }
                xmlBuilder.append("        </packagedElement>\n");
            }
        }
        xmlBuilder.append("      <!-- 流程分析图的Package -->\n");
        String lcfx = lcfx(sceneId);
        xmlBuilder.append(lcfx);
        xmlBuilder.append("      <!-- 数据流分析Package -->\n");
        String sjlfx = sjlfxPackage.sjlfx(scene2);
        xmlBuilder.append(sjlfx);
        xmlBuilder.append("      <!-- 系统模块Package -->\n");
        String s1 = generatePackage.generateFunctionModulePackage(sceneId);
        xmlBuilder.append(s1);
        xmlBuilder.append("      <!-- 实体Package -->\n");
        String s3 = generateConceptEntityPackage.generateConceptEntityPackage(sceneId);
        xmlBuilder.append(s3);
//        if (systemUseCaseConfirms != null){
//            for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
//                String s = generateSystem.generateSystemInteractionPackage(systemUseCaseConfirm.getId(),sceneId);
//                xmlBuilder.append(s);
//            }
//        }
        String xtjh1 = xtjh.xtjh(sceneId);
        xmlBuilder.append(xtjh1);
        xmlBuilder.append("    </uml:Model>\n");
        //生成系统用户的Profile
        //<SystemUserNode:SystemUser xmi:id="_OLCOwPQKEe-7wbFJdx1nvg" name="计划员" base_Actor="_ucedUMaNEe-AKMMoUTzQMA"/>
        //base_Actor为"_Role_" + role1.getId()
        xmlBuilder.append("      <!-- 系统用户Profile -->\n");
        stringBuilder.append("      <!-- 系统用户Profile -->\n");
        systemUserCache.clear(); // 清空缓存
        if(!role.isEmpty()){
            for (Role role1 : role) {
                String xmiId = "_SystemUser_" + role1.getId();
                String name = role1.getName();
                
                // 缓存name和xmi:id的映射关系
                systemUserCache.put(name, xmiId);
                
                xmlBuilder.append("    <SystemUserNode:SystemUser xmi:id=\"")
                        .append(xmiId)
                        .append("\" name=\"")
                        .append(name)
                        .append("\" base_Actor=\"_Role_")
                        .append(role1.getId())
                        .append("\"/>\n");
                stringBuilder.append("    <SystemUserNode:SystemUser xmi:id=\"")
                        .append(xmiId)
                        .append("\" name=\"")
                        .append(name)
                        .append("\" base_Actor=\"_Role_")
                        .append(role1.getId())
                        .append("\"/>\n");
            }
        }
        //生成参与者的Profile
        //<SystemUseCaseNode:SystemUseCaseActor xmi:id="_BNOfEPQLEe-7wbFJdx1nvg" base_Actor="_pa1S8MaOEe-AKMMoUTzQMA" name="计划员" associatedSystemUser="_OLCOwPQKEe-7wbFJdx1nvg"/>
        //- `base_Actor`：指定该UML Profile元素节点关联的UML Actor节点的`xmi:id`
        //- `associatedSystemUser`：指定该参与者实际关联的系统用户，其值为`SystemUserNode:SystemUser`元素节点的`xmi:id`
        //- `name`：该参与者的名称
        xmlBuilder.append("      <!-- 系统用例参与者的Profile -->\n");
        stringBuilder.append("      <!-- 系统用例参与者的Profile -->\n");
        cjzList.clear();
        if (!sceneUnits.isEmpty() && !role.isEmpty()) {
            for (SceneUnit sceneUnit : sceneUnits) {
                String userRole = sceneUnit.getUserRole();
                if (userRole != null && !userRole.isEmpty()) {
                    // 查找匹配的role
                    String associatedRoleId = "";
                    for (Role role1 : role) {
                        if (role1.getName().equals(userRole)) {
                            associatedRoleId = String.valueOf(role1.getId());
                            break;
                        }
                    }

                    // 生成SystemUseCaseActor Profile标签
                    xmlBuilder.append("    <SystemUseCaseNode:SystemUseCaseActor xmi:id=\"_SystemUseCaseActor_")
                            .append(sceneUnit.getId())
                            .append("\" base_Actor=\"")
                            .append(sceneUnit.getId()+"Actor")
                            .append("\" name=\"")
                            .append(userRole)
                            .append("\" associatedSystemUser=\"_SystemUser_")
                            .append(associatedRoleId)
                            .append("\"/>\n");
                    stringBuilder.append("    <SystemUseCaseNode:SystemUseCaseActor xmi:id=\"_SystemUseCaseActor_")
                            .append(sceneUnit.getId())
                            .append("\" base_Actor=\"")
                            .append(sceneUnit.getId()+"Actor")
                            .append("\" name=\"")
                            .append(userRole)
                            .append("\" associatedSystemUser=\"_SystemUser_")
                            .append(associatedRoleId)
                            .append("\"/>\n");
                    Canyuzhe canyuzhe = new Canyuzhe();
                    canyuzhe.setId("_SystemUseCaseActor_"+sceneUnit.getId());
                    canyuzhe.setName(userRole);
                    canyuzhe.setBase_Actor(sceneUnit.getId());
                    canyuzhe.setAssociatedSystemUser("_SystemUser_"+associatedRoleId);
                    cjzList.add(canyuzhe);
                }
            }
        }
        //生成系统用例图的Profile
        //<SystemUseCaseNode:SystemUseCaseDiagram xmi:id="_jaPmwCyaEfCQvNVHTCjwAQ" useCases="_Uz1-ECyaEfCQvNVHTCjwAQ _WgV8ICyaEfCQvNVHTCjwAQ _W5-kICyaEfCQvNVHTCjwAQ" actors="_EYPHQCyaEfCQvNVHTCjwAQ" name="物料需求计划SystemUseCase" associations="_gQbWICyaEfCQvNVHTCjwAQ" includes="_yACygCyaEfCQvNVHTCjwAQ _yWtmECyaEfCQvNVHTCjwAQ" generalizations="" refinedUnit="" base_Package="_6IbWQCyXEfCQvNVHTCjwAQ"/>
        //- *`useCases`：该系统用例图中所有系统用例Profile（`SystemUseCaseNode:SystemUseCase`）的id，数组，使用空格分隔*
        //- *`actors`：该系统用例图中所有参与者Profile（`SystemUseCaseNode:SystemUseCaseActor`）的id，数组，使用空格分隔*
        //- *`name`：该系统用例图名称*
        //- *`associations`：该系统用例图中所有association关系*，数组，使用空格分隔
        //- *`refinedUnit`：该**系统用例图详细描述**的**场景对象（8.18更新）***
        //- *`base_Package`：该系统用例Profile节点关联的唯一Package节点*
        xmlBuilder.append("      <!-- 系统用例图的Profile -->\n");
        stringBuilder.append("      <!-- 系统用例图的Profile -->\n");
        if(!allBySceneId.isEmpty()) {
            for (UseCaseDiagram useCaseDiagram : allBySceneId) {
                String name = useCaseDiagram.getName();
                StringBuilder useCases = new StringBuilder();
                StringBuilder actors = new StringBuilder();
                StringBuilder associations = new StringBuilder();
                String base_Package = useCaseDiagram.getId();
                String sceneUnitId = null;
                if (systemUseCaseConfirms != null){
                    for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                        //用业务用例id去查场景单元id
                        String businessUseCaseId = systemUseCaseConfirm.getBusinessUseCaseId();
                        BusinessUseCase businessUseCase = businessUseCaseRepository.findByCode(systemUseCaseConfirm.getCode());
                        //BusinessUseCase businessUseCase = byId.get();
                        //sceneUnitId = businessUseCase.getSceneUnitId();

                    }
                }
                // 只获取当前用例图的系统用例
                if (!JHList.isEmpty()) {
                    boolean first = true;
                    for (JH jh : JHList) {
                        // 检查当前JH对象是否属于当前用例图
                        if (jh.getTuName() != null && jh.getTuName().equals(useCaseDiagram.getName())) {
                            if (!first) {
                                useCases.append(" ");
                            }
                            useCases.append("_SystemUseCase_").append(jh.getId());
                            first = false;
                        }
                    }
                }

                // 只获取当前用例图的参与者
                if (!cjzList.isEmpty()) {
                    for (Canyuzhe canyuzhe : cjzList) {
                        // 检查当前参与者是否属于当前用例图
                        boolean isBelongToCurrentDiagram = false;
                        if (!sceneUnits.isEmpty()) {
                            for (SceneUnit sceneUnit : sceneUnits) {
                                if (sceneUnit.getName().equals(useCaseDiagram.getName())) {
                                    // 检查参与者ID是否匹配当前场景单元
                                    if (canyuzhe.getId().equals("_SystemUseCaseActor_" + sceneUnit.getId())) {
                                        isBelongToCurrentDiagram = true;
                                        break;
                                    }
                                }
                            }
                        }

                        if (isBelongToCurrentDiagram) {
                            if (actors.length() > 0) {
                                actors.append(" ");
                            }
                            actors.append(canyuzhe.getId());
                        }
                    }
                }

                // 只获取当前用例图的关联关系
                if (!associationInfoList.isEmpty()){
                    boolean first = true;
                    for (AssociationInfo associationProfile : associationInfoList) {
                        String usecase = associationProfile.usecaseId;
                        // 检查usecase是否包含在useCases中
                        if (useCases.toString().contains(usecase)) {
                            if (!first) {
                                associations.append(" ");
                            }
                            associations.append(associationProfile.associationId+"Profile");
                            first = false;
                        }
                    }
                }
                String s = null;
                FragmentIdExtractor.BusinessScenarioUnitInfo[] businessScenarioUnitInfos = null;
                UmlData umlData1 = umlDataRepository.findFirstBySceneId(sceneId);
                if (umlData1 == null){
                    s = null;
                    businessScenarioUnitInfos = null;
                }else {
                    String content = umlData1.getContent();
                    s = FragmentIdExtractor.extractBusinessScenarioId(content);
                    businessScenarioUnitInfos = FragmentIdExtractor.extractBusinessScenarioUnitInfo(content);
                }

                if (businessScenarioUnitInfos != null){
                    for (FragmentIdExtractor.BusinessScenarioUnitInfo businessScenarioUnitInfo : businessScenarioUnitInfos) {
                        //如果名称相等
                        if (businessScenarioUnitInfo.getName().equals(name)) {
                            s = businessScenarioUnitInfo.getXmiId();
                        }
                    }
                }

                xmlBuilder.append("    <SystemUseCaseNode:SystemUseCaseDiagram xmi:id=\"_SystemUser_")
                        .append(UUID.randomUUID())
                        .append("\" useCases=\"")
                        .append(useCases)
                        .append("\" actors=\"")
                        .append(actors)
                        .append("\" name=\"")
                        .append(name)
                        .append("\" associations=\"")
                        .append(associations)
                        .append("\" refinedUnit=\"")
                        .append(s)
                        .append("\" base_Package=\"")
                        .append(base_Package)
                        .append("\"/>\n");
                stringBuilder.append("    <SystemUseCaseNode:SystemUseCaseDiagram xmi:id=\"_SystemUser_")
                        .append(UUID.randomUUID())
                        .append("\" useCases=\"")
                        .append(useCases)
                        .append("\" actors=\"")
                        .append(actors)
                        .append("\" name=\"")
                        .append(name)
                        .append("\" associations=\"")
                        .append(associations)
                        .append("\" refinedUnit=\"")
                        .append(s)
                        .append("\" base_Package=\"")
                        .append(base_Package)
                        .append("\"/>\n");
            }
        }


        //生成系统确认用例的Profile
        //<SystemUseCaseNode:SystemUseCase xmi:id="_JbNNIPQLEe-7wbFJdx1nvg" name="查询物料需求计划" type="FunctionUseCase" preCondition="" postCondition="" base_UseCase="_X0DNAMaPEe-jR_wgJuOUKA"/>
        //- `base_UseCase`：该Profile元素节点关联的UML UseCase元素的`xmi:id`
        //- `name`：系统用例名称
        xmlBuilder.append("      <!-- 系统用例的Profile -->\n");
        stringBuilder.append("      <!-- 系统用例的Profile -->\n");
        if (!allBySceneId1.isEmpty()){
            for (UseCaseDiagram useCaseDiagram : allBySceneId1) {
                String diagramContent = useCaseDiagram.getDiagramContent();
                List<org.jdom2.Element> derivativeSystemUseCase = drawioParser.getDerivativeSystemUseCase(diagramContent);
                if (derivativeSystemUseCase != null){
                    for (org.jdom2.Element element : derivativeSystemUseCase) {
                        String value = element.getAttributeValue("value");
                        String id = element.getAttributeValue("id");
                        xmlBuilder.append("    <SystemUseCaseNode:SystemUseCase xmi:id=\"_SystemUseCase_")
                                .append(id)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_UseCase=\"")
                                .append(id)
                                .append("\"/>\n");
                        stringBuilder.append("    <SystemUseCaseNode:SystemUseCase xmi:id=\"_SystemUseCase_")
                                .append(id)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_UseCase=\"")
                                .append(id)
                                .append("\"/>\n");


                    }
                }
                // 生成SystemUseCase Profile标签
//                xmlBuilder.append("    <SystemUseCaseNode:SystemUseCase xmi:id=\"_SystemUseCase_")
//                        .append(useCaseDiagram.getId())
//                        .append("\" name=\"")
//                        .append(useCaseDiagram.getName())
//                        .append("\" base_UseCase=\"")
//                        .append(useCaseDiagram.getId())
//                        .append("\"/>\n");
//                JH jh = new JH();
//                jh.setId(useCaseDiagram.getId());
//                jh.setName(useCaseDiagram.getName());
//                jh.setBase_UseCase(useCaseDiagram.getId());
//                JHList.add(jh);
            }
        }

        //生成association关系的Profile
        //<SystemUseCaseRelationships:SystemUseCaseAssociation xmi:id="_gQbWICyaEfCQvNVHTCjwAQ" actor="_EYPHQCyaEfCQvNVHTCjwAQ" usecase="_Uz1-ECyaEfCQvNVHTCjwAQ" base_Association="_TACeICyaEfCQvNVHTCjwAQ"/>
        //- *`actor`：该association关系中关联的参与者Profile（`SystemUseCaseNode:SystemUseCaseActor`）的id，唯一*
        //- *`usecase`：该association关系中关联的系统用例Profile（`SystemUseCaseNode:SystemUseCase`）的id，唯一*
        //- *`base_Association`：该Association Profile节点关联的UML Association节点id
        xmlBuilder.append("      <!-- association关系的Profile -->\n");
        stringBuilder.append("      <!-- association关系的Profile -->\n");
        associationProfiles.clear();
        for (AssociationInfo info : associationInfoList) {
            xmlBuilder.append("    <SystemUseCaseRelationships:SystemUseCaseAssociation xmi:id=\"")
                    .append(info.associationId+"Profile")
                    .append("\" actor=\"")
                    .append(info.actorId)
                    .append("\" usecase=\"")
                    .append(info.usecaseId)
                    .append("\" base_Association=\"")
                    .append(info.baseAssociationId)
                    .append("\"/>\n");
            stringBuilder.append("    <SystemUseCaseRelationships:SystemUseCaseAssociation xmi:id=\"")
                    .append(info.associationId+"Profile")
                    .append("\" actor=\"")
                    .append(info.actorId)
                    .append("\" usecase=\"")
                    .append(info.usecaseId)
                    .append("\" base_Association=\"")
                    .append(info.baseAssociationId)
                    .append("\"/>\n");
            AssociationProfile associationProfile = new AssociationProfile(info.associationId+"Profile",info.actorId,info.usecaseId,info.baseAssociationId);
            associationProfiles.add(associationProfile);
        }
        associationInfoList.clear();
        //生成统用例与业务用例精化关系（8.18更新）Profile
        //<SystemAndBusinessUseCaseRefinement:UseCaseMappig xmi:id="_O5I1cPQLEe-7wbFJdx1nvg" systemUseCase="_HijCYPQLEe-7wbFJdx1nvg" businessUseCase="_14KscMaFEe-GiosJiOFyEw" base_Class="_tMYAAMaQEe-jR_wgJuOUKA"/>
        //- `base_Class`：指定该Profile元素关联的UML Class元素节点，值为`<packagedElement xmi:type="uml:Class" />`元素节点的`xmi:id`
        //- ***`businessUseCase`：存在对应关系的业务用例，其值为系统用例图Package节点`<packagedElement xmi:type="uml:Package" />`的`xmi:id` （8.18更新）***
        //- `systemUseCase`：与指定活动对应的用例，其值为UML Profile节点`<SystemUseCaseNode:SystemUseCase />`的`xmi:id`数组，至少存在一个值
        
        // 先建立 useCaseDiagram.getName() 到 useCaseDiagram.getId() 的映射
        Map<String, String> useCaseDiagramNameToIdMap = new HashMap<>();
        for (UseCaseDiagram useCaseDiagram : allBySceneId) {
            useCaseDiagramNameToIdMap.put(useCaseDiagram.getName(), useCaseDiagram.getId());
        }
        
        xmlBuilder.append("      <!-- 生成统用例与业务用例精化关系（8.18更新）Profile -->\n");
        stringBuilder.append("      <!-- 生成统用例与业务用例精化关系（8.18更新）Profile -->\n");
        // 查询需求的xml
        UmlData requirementUmlData = umlDataRepository.findFirstBySceneId(sceneId);
        String requirementContent = requirementUmlData != null ? requirementUmlData.getContent() : "";
        
        for (UseCaseDiagram useCaseDiagram : allBySceneId) {
            if (!businessUseCaseList.isEmpty()){
                for (BusinessUseCase businessUseCase : businessUseCaseList) {
                    String businessUseCaseName = businessUseCase.getName();
                    // 判断条件：只有当businessUseCaseName等于useCaseDiagram.getName()时才继续处理
                    if (businessUseCaseName != null && businessUseCaseName.equals(useCaseDiagram.getName())) {
                        // 查询出需求packagedElement xmi:type="uml:UseCase"标签name等于businessUseCaseName的xmi:id
                        String businessUseCaseXmiId = FragmentIdExtractor.extractUseCaseIdByName(requirementContent, businessUseCaseName);
                        
                        // 从当前用例图直接获取派生系统用例并生成标签
                        String diagramContent = useCaseDiagram.getDiagramContent();
                        List<org.jdom2.Element> derivativeSystemUseCase = drawioParser.getDerivativeSystemUseCase(diagramContent);
                        if (derivativeSystemUseCase != null && !derivativeSystemUseCase.isEmpty()){
                            for (org.jdom2.Element element : derivativeSystemUseCase) {
                                String id = element.getAttributeValue("id");
                                String base_Class = id + "JH";
                                String currentSystemUseCaseId = "_SystemUseCase_" + id;
                                //创建确认系统用例的Package标签
                                xmlBuilder.append("    <SystemAndBusinessUseCaseRefinement:UseCaseMappig xmi:id=\"")
                                        .append(UUID.randomUUID())
                                        .append("\" systemUseCase=\"")
                                        .append(currentSystemUseCaseId)  // 当前系统用例的id
                                        .append("\" businessUseCase=\"")
                                        .append(businessUseCaseXmiId)  // 当前业务用例的xmi:id
                                        .append("\" base_Class=\"")
                                        .append(base_Class)
                                        .append("\"/>\n");
                                stringBuilder.append("    <SystemAndBusinessUseCaseRefinement:UseCaseMappig xmi:id=\"")
                                        .append(UUID.randomUUID())
                                        .append("\" systemUseCase=\"")
                                        .append(currentSystemUseCaseId)  // 当前系统用例的id
                                        .append("\" businessUseCase=\"")
                                        .append(businessUseCaseXmiId)  // 当前业务用例的xmi:id
                                        .append("\" base_Class=\"")
                                        .append(base_Class)
                                        .append("\"/>\n");
                            }
                        }
                    }
                }
            }
        }
        // 建立子图名称到ProcessAnalyze id的映射（用于顶层图节点查找对应子图）
        Map<String, String> subDiagramNameToProcessAnalyzeIdMap = new HashMap<>();
        
        List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findAllBySceneId(sceneId);
        // 第一轮：收集所有子图的名称和ProcessAnalyze id的映射
        if (!useCaseDiagrams.isEmpty()) {
            for (UseCaseDiagram useCaseDiagram : useCaseDiagrams) {
                String diagramName = useCaseDiagram.getName();
                String diagramId = useCaseDiagram.getId();
                if (diagramName != null && !diagramName.isEmpty()) {
                    subDiagramNameToProcessAnalyzeIdMap.put(diagramName, "_ProcessAnalyze_" + diagramId);
                }
            }
        }
        
        if (!useCaseDiagrams.isEmpty()) {
            for (UseCaseDiagram useCaseDiagram : useCaseDiagrams) {
                String id = useCaseDiagram.getId();
                // 操作流分析对象
                FlowDiagram byUseCaseDiagramId = flowDiagramRepository.findByUseCaseDiagramId(id);
                if (byUseCaseDiagramId == null) {
                    continue;
                }
                String content = byUseCaseDiagramId.getContent();
                // 创建Activity节点
                String activityId = "_Activity_" + id;
                // 收集所有节点ID用于node属性
                StringBuilder nodeIds = new StringBuilder();
                // 使用XPath查找所有节点元素
                // 解析XML内容
                DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();
                XPath xpath = XPathFactory.newInstance().newXPath();
                Document document = builder.parse(new InputSource(new StringReader(content)));
                // 查找起始节点
                NodeList initialNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'shape=ellipse')]]").evaluate(document, XPathConstants.NODESET);
                for (int i = 0; i < initialNodes.getLength(); i++) {
                    Element node = (Element) initialNodes.item(i);
                    String nodeId = "_ProcessNode_" + node.getAttribute("id");
                    if (nodeIds.length() > 0) nodeIds.append(" ");
                    nodeIds.append(nodeId);
                }
                // 查找操作节点
                NodeList actionNodes = (NodeList) xpath.compile("//mxCell[@type='SwimmingLaneElement']").evaluate(document, XPathConstants.NODESET);
                for (int i = 0; i < actionNodes.getLength(); i++) {
                    Element node = (Element) actionNodes.item(i);
                    String nodeId = "_ProcessNode_" + node.getAttribute("id");
                    String nodeValue = node.getAttribute("value");
                    if (nodeIds.length() > 0) nodeIds.append(" ");
                    nodeIds.append(nodeId);
                }
                // 查找结束节点
                NodeList finalNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'actFinal')]]").evaluate(document, XPathConstants.NODESET);
                for (int i = 0; i < finalNodes.getLength(); i++) {
                    Element node = (Element) finalNodes.item(i);
                    String nodeId = "_ProcessNode_" + node.getAttribute("id");
                    if (nodeIds.length() > 0) nodeIds.append(" ");
                    nodeIds.append(nodeId);
                }
                // 查找连接边
                NodeList edges = (NodeList) xpath.compile("//mxCell[@edge='1']").evaluate(document, XPathConstants.NODESET);
                for (int i = 0; i < edges.getLength(); i++) {
                    Element edge = (Element) edges.item(i);
                    String edgeId = "_Edge_" + edge.getAttribute("id");
                    String sourceId = "_Node_" + edge.getAttribute("source");
                    String targetId = "_Node_" + edge.getAttribute("target");
                    if (nodeIds.length() > 0) nodeIds.append(" ");
                    //nodeIds.append(edgeId);
                }
                xmlBuilder.append("      <!-- 流程分析图的Profile -->\n");
                stringBuilder.append("      <!-- 流程分析图的Profile -->\n");
                // 生成UML Profile - ProcessAnalyze（子图，isTop=false）
                String processAnalyzeId = "_ProcessAnalyze_" + id;
                xmlBuilder.append(generateProcessAnalyzeProfile(id, activityId, nodeIds.toString(), sceneId, false));
                stringBuilder.append(generateProcessAnalyzeProfile(id, activityId, nodeIds.toString(), sceneId, false));

                // 生成UML Profile - ProcessNode（子图节点的relatedProcessAnalyze属性为空）
                xmlBuilder.append("      <!-- 流程分析节点的Profile -->\n");
                stringBuilder.append("      <!-- 流程分析节点的Profile -->\n");
                xmlBuilder.append(generateProcessNodeProfiles(activityId, initialNodes, actionNodes, finalNodes, ""));
                stringBuilder.append(generateProcessNodeProfiles(activityId, initialNodes, actionNodes, finalNodes, ""));
            }
        }
        
        // 处理总图（顶层图，isTop=true）
        Restful generalFlowTotalDiagramResult = flowDiagramService.getGeneralFlowTotalDiagram(sceneId);
        if (generalFlowTotalDiagramResult != null && generalFlowTotalDiagramResult.getData() != null) {
            FlowDiagramTotal flowDiagramTotal = (FlowDiagramTotal) generalFlowTotalDiagramResult.getData();
            if (flowDiagramTotal != null && flowDiagramTotal.getContent() != null && !flowDiagramTotal.getContent().isEmpty()) {
                String totalId = flowDiagramTotal.getId();
                String totalContent = flowDiagramTotal.getContent();
                String totalActivityId = "_Activity_" + totalId;
                StringBuilder totalNodeIds = new StringBuilder();
                
                try {
                    DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
                    DocumentBuilder builder = documentBuilderFactory.newDocumentBuilder();
                    XPath xpath = XPathFactory.newInstance().newXPath();
                    Document document = builder.parse(new InputSource(new StringReader(totalContent)));
                    
                    // 查找起始节点
                    NodeList initialNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'shape=ellipse')]]").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < initialNodes.getLength(); i++) {
                        Element node = (Element) initialNodes.item(i);
                        String nodeId = "_ProcessNode_" + node.getAttribute("id");
                        if (totalNodeIds.length() > 0) totalNodeIds.append(" ");
                        totalNodeIds.append(nodeId);
                    }
                    // 查找操作节点
                    NodeList actionNodes = (NodeList) xpath.compile("//mxCell[@type='SwimmingLaneElement']").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < actionNodes.getLength(); i++) {
                        Element node = (Element) actionNodes.item(i);
                        String nodeId = "_ProcessNode_" + node.getAttribute("id");
                        if (totalNodeIds.length() > 0) totalNodeIds.append(" ");
                        totalNodeIds.append(nodeId);
                    }
                    // 查找结束节点
                    NodeList finalNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'actFinal')]]").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < finalNodes.getLength(); i++) {
                        Element node = (Element) finalNodes.item(i);
                        String nodeId = "_ProcessNode_" + node.getAttribute("id");
                        if (totalNodeIds.length() > 0) totalNodeIds.append(" ");
                        totalNodeIds.append(nodeId);
                    }
                    
                    xmlBuilder.append("      <!-- 总图流程分析图的Profile（顶层图） -->\n");
                    stringBuilder.append("      <!-- 总图流程分析图的Profile（顶层图） -->\n");
                    // 生成总图的ProcessAnalyze（isTop=true）
                    String totalProcessAnalyzeId = "_ProcessAnalyze_" + totalId;
                    xmlBuilder.append(generateProcessAnalyzeProfile(totalId, totalActivityId, totalNodeIds.toString(), sceneId, true));
                    stringBuilder.append(generateProcessAnalyzeProfile(totalId, totalActivityId, totalNodeIds.toString(), sceneId, true));
                    
                    // 生成总图的ProcessNode（顶层图节点的relatedProcessAnalyze属性指向其代表的子图）
                    xmlBuilder.append("      <!-- 总图流程分析节点的Profile -->\n");
                    stringBuilder.append("      <!-- 总图流程分析节点的Profile -->\n");
                    xmlBuilder.append(generateProcessNodeProfilesForTopLevel(totalActivityId, initialNodes, actionNodes, finalNodes, subDiagramNameToProcessAnalyzeIdMap));
                    stringBuilder.append(generateProcessNodeProfilesForTopLevel(totalActivityId, initialNodes, actionNodes, finalNodes, subDiagramNameToProcessAnalyzeIdMap));
                } catch (Exception e) {
                    // 解析异常，跳过总图处理
                }
            }
        }
        xmlBuilder.append("      <!-- 数据流分析的Profile -->\n");
        stringBuilder.append("      <!-- 数据流分析的Profile -->\n");
        String s = sjlfxPackage.generateDataFlowProfileDefinition(sceneId);
        xmlBuilder.append(s);
        stringBuilder.append(s);
        xmlBuilder.append("      <!-- 系统模块的Profile -->\n");
        stringBuilder.append("      <!-- 系统模块的Profile -->\n");
        String s2 = generatePackage.generateSystemModuleProfileDefinition(sceneId);
        xmlBuilder.append(s2);
        stringBuilder.append(s2);
        String s4 = generateConceptEntityPackage.generateEntityProfileDefinition();
        xmlBuilder.append(s4);
        stringBuilder.append(s4);
        // 生成系统交互图Profile（包含SystemInteractionDiagram:SystemInteractionDiagram标签）
        if (systemUseCaseConfirms != null){
            for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                String s5 = generateSystem.generateSystemInteractionProfileDefinition(systemUseCaseConfirm.getId(),projectId,sceneId);
                xmlBuilder.append(s5);
                stringBuilder.append(s5);
            }
        }
        //系统交互组合片段
        List<String> operandList = MxGraphToUmlConverter.operandList;
        for (String s12 : operandList) {
            xmlBuilder.append("<SystemInteractionControl:SystemInteractionCombinedFragment ")
                    .append("xmi:id=\"").append(generateId()).append("\" ")
                    .append("base_CombinedFragment=\"").append(s12).append("\" ") // 修正：添加缺失的引号和空格
                    .append("systemInteractOperand=\"").append("").append("\" />\n"); // 修正：添加缺失的空格
            stringBuilder.append("<SystemInteractionControl:SystemInteractionCombinedFragment ")
                    .append("xmi:id=\"").append(generateId()).append("\" ")
                    .append("base_CombinedFragment=\"").append(s12).append("\" ") // 修正：添加缺失的引号和空格
                    .append("systemInteractOperand=\"").append("").append("\" />\n"); // 修正：添加缺失的空格
        }
        HashMap<String, ArrayList<String>> interactionOperand = MxGraphToUmlConverter.InteractionOperand;
        
        // 根据interactionOperand map的key生成SystemInteractionControl:SystemInteractionOperand标签
        for (String key : interactionOperand.keySet()) {
            ArrayList<String> messageIds = interactionOperand.get(key);
            String containedSystemMessages = String.join(" ", messageIds);
            
            xmlBuilder.append("<SystemInteractionControl:SystemInteractionOperand ")
                    .append("xmi:id=\"").append(generateId()).append("\" ")
                    .append("base_InteractionOperand=\"").append(key).append("\" ")
                    .append("containedSystemMessages=\"").append(containedSystemMessages).append("\" ")
                    .append("/>\n");
            stringBuilder.append("<SystemInteractionControl:SystemInteractionOperand ")
                    .append("xmi:id=\"").append(generateId()).append("\" ")
                    .append("base_InteractionOperand=\"").append(key).append("\" ")
                    .append("containedSystemMessages=\"").append(containedSystemMessages).append("\" ")
                    .append("/>\n");
        }


        xmlBuilder.append("\n  <!-- 角色与用户映射Profile：关联业务角色与系统用户 -->\n");
        // 缓存系统用户信息
        //查询需求的xml
        List<FragmentIdExtractor.BusinessRoleInfo> businessRoleInfos = new ArrayList<>();
        UmlData umlData1 = umlDataRepository.findFirstBySceneId(sceneId);
        if (umlData1 != null){
            String content = umlData1.getContent();
            //从content
            businessRoleInfos = FragmentIdExtractor.extractBusinessRoles(content);
        }

        // 遍历系统用户，为每个用户生成映射关系
        for (SystemUser systemUser : systemUsers) {
            // 生成唯一的Profile ID
            String profileId = generateUniqueId();
            String businessRoleId = null;
            // 获取业务角色ID（从需求UML中获取）
            for (FragmentIdExtractor.BusinessRoleInfo businessRoleInfo : businessRoleInfos) {
                if (systemUser.getRoleName().equals(businessRoleInfo.getName())){
                    businessRoleId = businessRoleInfo.getXmiId();
                }
            }
            // 如果找不到对应的业务角色，则跳过
            if (businessRoleId == null || businessRoleId.isEmpty()) {
                continue;
            }

            // 生成基础Class ID（这里使用系统用户的UML Actor ID作为关联的Class）
            String baseClassId = systemUser.getUmlActorId();
            // 生成系统用户节点ID
            String systemUserId = "_SystemUser_" + systemUser.getRoleId();
            // 生成映射标签
            xmlBuilder.append("  <RoleAndUserRefinement:UserMapping ")
                    .append("xmi:id=\"").append(profileId).append("\" ")
                    .append("base_Class=\"").append(baseClassId).append("\" ")
                    .append("businessRole=\"").append(businessRoleId).append("\" ")
                    .append("systemUser=\"").append(systemUserId).append("\" ")
                    .append("/>\n");
            stringBuilder.append("  <RoleAndUserRefinement:UserMapping ")
                    .append("xmi:id=\"").append(profileId).append("\" ")
                    .append("base_Class=\"").append(baseClassId).append("\" ")
                    .append("businessRole=\"").append(businessRoleId).append("\" ")
                    .append("systemUser=\"").append(systemUserId).append("\" ")
                    .append("/>\n");
        }

        StringBuilder stringBuilder2 = xtjh.stringBuilderP;
        stringBuilder.append(stringBuilder2);
        xmlBuilder.append("</xmi:XMI>");

        //return xmlBuilder.toString();
        //查询需求的xml
        UmlData umlData2 = umlDataRepository.findFirstBySceneId(sceneId);
        if (umlData2 != null){
            String content = umlData2.getContent();
            //提取设计里面的uml:Model
            String v1 = FragmentIdExtractor.extractUmlModelContent(xmlBuilder.toString());
            //把设计的上半部分插入到需求里面的指定位置
            String v2 = FragmentIdExtractor.insertContentIntoBusinessScenarioPackage(content, v1);
            //需要把stringBuilder放在</xmi:XMI>标签对里面的最后
            String v3 = FragmentIdExtractor.insertContentBeforeXmiEndTag(v2, stringBuilder.toString());

            StringBuilder stringBuilder1 = new StringBuilder();
            stringBuilder1.append("<xmi:XMI xmlns:xmi=\"http://www.omg.org/spec/XMI/20131001\" xmlns:BusinessUseCaseRelationships=\"http://BusinessUseCase/schemas/BusinessUseCaseRelationships/_iaZawHKgEfCiz768AhFuug/2\"\n" +
                    "         xmlns:BusinessStateMachineRelationships=\"http://BusinessStateMachine/schemas/BusinessStateMachineRelationships/_EjgXUy7LEfCqVsKRFCaAbg/0\" xmlns:BusinessBoundaryNode=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8\" xmlns:BusinessDataflowDiagram=\"http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9\" xmlns:BusinessFlowDiagram=\"http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9\" xmlns:BusinessObjectNode=\"http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0\" xmlns:BusinessRoleNode=\"http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0\" xmlns:BusinessScenarioNode=\"http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioRelationships=\"http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2\" xmlns:BusinessScenarioUnitNode=\"http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2\" xmlns:BusinessStateMachineNode=\"http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0\" xmlns:BusinessStateMachineRefinement=\"http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0\" xmlns:BusinessUseCaseNode=\"http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2\" xmlns:DataflowOneFlow=\"http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2\" xmlns:DataflowOneNode=\"http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2\" xmlns:EnterpriseNode=\"http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9\" xmlns:Entity=\"http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1\" xmlns:EntityObjectRefinement=\"http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1\" xmlns:EntityRelationships=\"http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1\" xmlns:ModuleAndUseCaseRefinement=\"http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9\" xmlns:ProcessNode=\"http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5\" xmlns:RoleAndUserRefinement=\"http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0\" xmlns:SystemAndBusinessUseCaseRefinement=\"http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3\" xmlns:SystemInteractObject=\"http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9\" xmlns:SystemInteractTransition=\"http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionControl=\"http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9\" xmlns:SystemInteractionDiagram=\"http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9\" xmlns:SystemModule=\"http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9\" xmlns:SystemModuleRelationships=\"http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9\" xmlns:SystemUseCaseNode=\"http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3\" xmlns:SystemUseCaseRelationships=\"http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3\" xmlns:SystemUserNode=\"http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0\" xmlns:ecore=\"http://www.eclipse.org/emf/2002/Ecore\" xmlns:uml=\"http://www.omg.org/spec/UML/20131001\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmi:version=\"20131001\" xsi:schemaLocation=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_T9WkZIbWEfCie9CaiW1dww/8 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkZYbWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessDataflowDiagram/_Qz78bobWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78b4bWEfCie9CaiW1dww http://EnterpriseModel/schemas/BusinessFlowDiagram/_Qz78U4bWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Qz78VIbWEfCie9CaiW1dww http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3qs0Sy8EfCfD_nfswUzEA http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3rT5iy8EfCfD_nfswUzEA http://BusinessActivity/schemas/BusinessScenarioNode/_Sm3cQIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm4qYIcHEfCNePBS8L8VqA http://BusinessActivity/schemas/BusinessScenarioRelationships/_Sm5RcIcHEfCNePBS8L8VqA/2 /MOMRequirementProfile/BusinessActivity.profile.uml#_Sm54gIcHEfCNePBS8L8VqA http://BusinessScenario/schemas/BusinessScenarioUnitNode/_T9WkfYbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/BusinessScenario.profile.uml#_T9WkfobWEfCie9CaiW1dww http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXPC7LEfCqVsKRFCaAbg http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0 /MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXVS7LEfCqVsKRFCaAbg http://BusinessUseCase/schemas/BusinessUseCaseNode/_iaZawHKgEfCiz768AhFuug/2 /MOMRequirementProfile/BusinessUseCase.profile.uml#_iab3AHKgEfCiz768AhFuug http://DataflowOne/schemas/DataflowOneFlow/_YZ1W3IbWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1W3YbWEfCie9CaiW1dww http://DataflowOne/schemas/DataflowOneNode/_YZ1Ws4bWEfCie9CaiW1dww/2 ../MOMRequirementProfile/DataflowOne.profile.uml#_YZ1WtIbWEfCie9CaiW1dww http://EnterpriseModel/schemas/EnterpriseNode/_Q0A00IbWEfCie9CaiW1dww/9 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_Q0A00YbWEfCie9CaiW1dww http://ConceptEntity/schemas/Entity/_XVTRUHkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRUXkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityObjectRefinement/_XVTRb3kREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVTRcHkREfCuaYjIgUJ1VA http://ConceptEntity/schemas/EntityRelationships/_XVTRgnkREfCuaYjIgUJ1VA/1 /MOMRequirementProfile/ConceptEntity.profile.uml#_XVT4YHkREfCuaYjIgUJ1VA http://SystemModule/schemas/ModuleAndUseCaseRefinement/_0BfbK4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbLIcWEfCGfp6h1B-Tzw http://ProcessAnalyze/schemas/ProcessNode/_qNyMw4cTEfCGfp6h1B-Tzw/5 ../MOMRequirementProfile/ProcessAnalyze.profile.uml#_qNyMxIcTEfCGfp6h1B-Tzw http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvSS7UEfCRDeTnjAkHVQ http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_aVQcm4cNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQcnIcNEfCUvbg0rhJtzg http://SystemInteraction/schemas/SystemInteractObject/_rBPLgocqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTc8IcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractTransition/_rBTdF4cqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdGIcqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionControl/_rBTdNYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdNocqEfCPMIyI_oAOag http://SystemInteraction/schemas/SystemInteractionDiagram/_rBTdXYcqEfCPMIyI_oAOag/9 ../MOMRequirementProfile/SystemInteraction.profile.uml#_rBTdXocqEfCPMIyI_oAOag http://SystemModule/schemas/SystemModule/_0Baio4cWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BaipIcWEfCGfp6h1B-Tzw http://SystemModule/schemas/SystemModuleRelationships/_0BfbIIcWEfCGfp6h1B-Tzw/9 ../MOMRequirementProfile/SystemModule.profile.uml#_0BfbIYcWEfCGfp6h1B-Tzw http://SystemUseCase/schemas/SystemUseCaseNode/_aVJu4IcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVOAUIcNEfCUvbg0rhJtzg http://SystemUseCase/schemas/SystemUseCaseRelationships/_aVQckIcNEfCUvbg0rhJtzg/3 ../MOMRequirementProfile/SystemUseCase.profile.uml#_aVQckYcNEfCUvbg0rhJtzg http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvLC7UEfCRDeTnjAkHVQ\">\n");
            //把v3的xmi:XMI命命空间换为stringBuilder1
            String v4 = FragmentIdExtractor.replaceXmiNamespaceDeclaration(v3, stringBuilder1.toString());
            return v4;
        }else {
            return null;
        }
//        return string;
//        return xmlBuilder.toString();
    }

    // 在类中添加一个内部类来保存Association信息
    private static class AssociationInfo {
        String associationId;
        String actorId;
        String usecaseId;
        String baseAssociationId;

        AssociationInfo(String associationId, String actorId, String usecaseId, String baseAssociationId) {
            this.associationId = associationId;
            this.actorId = actorId;
            this.usecaseId = usecaseId;
            this.baseAssociationId = baseAssociationId;
        }
    }

    // 在类中添加一个列表来保存所有Association信息
    private List<AssociationInfo> associationInfoList = new ArrayList<>();

    //创建一个系统用例与业务用例精化关系的Profile对象
    private List<JH> JHList = new ArrayList<>();
    private static class JH {
        private String id;
        private String tuName;
        private String name;
        private String base_UseCase;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getTuName(){
            return tuName;
        }
        public void setTuName(String tuName){
            this.tuName = tuName;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getBase_UseCase() { return base_UseCase; }
        public void setBase_UseCase(String base_UseCase) { this.base_UseCase = base_UseCase; }

    }

    //创建参与者的数组
    List<Canyuzhe> cjzList = new ArrayList<>();

    //创建系统用例关系：association关系Package的数组
    List<Association> associationList = new ArrayList<>();

    //写流程分析的xml
    //写流程分析的xml
    // 写流程分析的xml
    public String lcfx(String sceneId) {
        StringBuilder xmlBuilder = new StringBuilder();
        // 流程分析节点的Package
        // 查询流程分析图的数据
        List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findAllBySceneId(sceneId);
        if (!useCaseDiagrams.isEmpty()) {
            for (UseCaseDiagram useCaseDiagram : useCaseDiagrams) {
                String id = useCaseDiagram.getId();
                String name = useCaseDiagram.getName();
                // 操作流分析对象
                FlowDiagram byUseCaseDiagramId = flowDiagramRepository.findByUseCaseDiagramId(id);
                if (byUseCaseDiagramId == null) {
                    continue;
                }
                String content = byUseCaseDiagramId.getContent();
                if (content != null && !content.isEmpty()) {
                    try {
                        // 解析XML内容
                        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                        DocumentBuilder builder = factory.newDocumentBuilder();
                        Document document = builder.parse(new InputSource(new StringReader(content)));
                        // 创建Activity节点
                        String activityId = "_Activity_" + id;

                        // 收集所有节点ID用于node属性
                        StringBuilder nodeIds = new StringBuilder();
                        // 使用XPath查找所有节点元素
                        XPath xpath = XPathFactory.newInstance().newXPath();

                        // 查找起始节点
                        NodeList initialNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'shape=ellipse')]]").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < initialNodes.getLength(); i++) {
                            Element node = (Element) initialNodes.item(i);
                            String nodeId = "_Node_" + node.getAttribute("id");
                            if (nodeIds.length() > 0) nodeIds.append(" ");
                            nodeIds.append(nodeId);
                        }

                        // 查找操作节点
                        NodeList actionNodes = (NodeList) xpath.compile("//mxCell[@type='SwimmingLaneElement']").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < actionNodes.getLength(); i++) {
                            Element node = (Element) actionNodes.item(i);
                            String nodeId = "_Node_" + node.getAttribute("id");
                            if (nodeIds.length() > 0) nodeIds.append(" ");
                            nodeIds.append(nodeId);
                        }

                        // 查找结束节点
                        NodeList finalNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'actFinal')]]").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < finalNodes.getLength(); i++) {
                            Element node = (Element) finalNodes.item(i);
                            String nodeId = "_Node_" + node.getAttribute("id");
                            if (nodeIds.length() > 0) nodeIds.append(" ");
                            nodeIds.append(nodeId);
                        }

                        // 查找连接边
                        NodeList edges = (NodeList) xpath.compile("//mxCell[@edge='1']").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < edges.getLength(); i++) {
                            Element edge = (Element) edges.item(i);
                            String edgeId = "_ProcessNode_" + edge.getAttribute("id");
                            if (nodeIds.length() > 0) nodeIds.append(" ");
                            //nodeIds.append(edgeId);
                        }

                        // 生成Activity节点，包含node属性
                        xmlBuilder.append("        <packagedElement xmi:type=\"uml:Activity\" xmi:id=\"")
                                .append(activityId)
                                .append("\" name=\"")
                                .append(name)
                                .append("SystemProcess\" node=\"")
                                .append(nodeIds.toString())
                                .append("\" group=\"")
                                .append(byUseCaseDiagramId.getId())
                                .append("\">\n");

                        // 生成节点元素
                        // 查找起始节点
                        initialNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'shape=ellipse')]]").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < initialNodes.getLength(); i++) {
                            Element node = (Element) initialNodes.item(i);
                            String nodeId = "_Node_" + node.getAttribute("id");

                            // 生成InitialNode
                            xmlBuilder.append("            <node xmi:type=\"uml:InitialNode\" xmi:id=\"")
                                    .append(nodeId)
                                    .append("\" name=\"InitialNode\"/>\n");
                        }

                        // 查找操作节点
                        actionNodes = (NodeList) xpath.compile("//mxCell[@type='SwimmingLaneElement']").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < actionNodes.getLength(); i++) {
                            Element node = (Element) actionNodes.item(i);
                            String nodeId = "_Node_" + node.getAttribute("id");
                            String nodeValue = node.getAttribute("value");

                            // 生成OpaqueAction节点
                            xmlBuilder.append("            <node xmi:type=\"uml:OpaqueAction\" xmi:id=\"")
                                    .append(nodeId)
                                    .append("\" name=\"")
                                    .append(nodeValue)
                                    .append("\"/>\n");
                        }

                        // 查找结束节点
                        finalNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'actFinal')]]").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < finalNodes.getLength(); i++) {
                            Element node = (Element) finalNodes.item(i);
                            String nodeId = "_Node_" + node.getAttribute("id");

                            // 生成ActivityFinalNode
                            xmlBuilder.append("            <node xmi:type=\"uml:ActivityFinalNode\" xmi:id=\"")
                                    .append(nodeId)
                                    .append("\" name=\"FinalNode\"/>\n");
                        }

                        // 查找连接边
                        edges = (NodeList) xpath.compile("//mxCell[@edge='1']").evaluate(document, XPathConstants.NODESET);
                        for (int i = 0; i < edges.getLength(); i++) {
                            Element edge = (Element) edges.item(i);
                            String edgeId = "_Edge_" + edge.getAttribute("id");
                            String sourceId = "_Node_" + edge.getAttribute("source");
                            String targetId = "_Node_" + edge.getAttribute("target");

                            // 生成ControlFlow边
                            xmlBuilder.append("            <edge xmi:type=\"uml:ControlFlow\" xmi:id=\"")
                                    .append(edgeId)
                                    .append("\" source=\"")
                                    .append(sourceId)
                                    .append("\" target=\"")
                                    .append(targetId)
                                    .append("\"/>\n");
                        }

                        xmlBuilder.append("        </packagedElement>\n");

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        
        // 处理总图的UML Activity标签
        Restful generalFlowTotalDiagramResult = flowDiagramService.getGeneralFlowTotalDiagram(sceneId);
        if (generalFlowTotalDiagramResult != null && generalFlowTotalDiagramResult.getData() != null) {
            FlowDiagramTotal flowDiagramTotal = (FlowDiagramTotal) generalFlowTotalDiagramResult.getData();
            if (flowDiagramTotal != null && flowDiagramTotal.getContent() != null && !flowDiagramTotal.getContent().isEmpty()) {
                String totalId = flowDiagramTotal.getId();
                String totalContent = flowDiagramTotal.getContent();
                String totalActivityId = "_Activity_" + totalId;
                
                try {
                    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                    DocumentBuilder builder = factory.newDocumentBuilder();
                    Document document = builder.parse(new InputSource(new StringReader(totalContent)));
                    XPath xpath = XPathFactory.newInstance().newXPath();
                    
                    // 收集所有节点ID用于node属性
                    StringBuilder totalNodeIds = new StringBuilder();
                    
                    // 查找起始节点
                    NodeList initialNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'shape=ellipse')]]").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < initialNodes.getLength(); i++) {
                        Element node = (Element) initialNodes.item(i);
                        String nodeId = "_Node_" + node.getAttribute("id");
                        if (totalNodeIds.length() > 0) totalNodeIds.append(" ");
                        totalNodeIds.append(nodeId);
                    }
                    
                    // 查找操作节点
                    NodeList actionNodes = (NodeList) xpath.compile("//mxCell[@type='SwimmingLaneElement']").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < actionNodes.getLength(); i++) {
                        Element node = (Element) actionNodes.item(i);
                        String nodeId = "_Node_" + node.getAttribute("id");
                        if (totalNodeIds.length() > 0) totalNodeIds.append(" ");
                        totalNodeIds.append(nodeId);
                    }
                    
                    // 查找结束节点
                    NodeList finalNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'actFinal')]]").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < finalNodes.getLength(); i++) {
                        Element node = (Element) finalNodes.item(i);
                        String nodeId = "_Node_" + node.getAttribute("id");
                        if (totalNodeIds.length() > 0) totalNodeIds.append(" ");
                        totalNodeIds.append(nodeId);
                    }
                    
                    // 生成Activity节点，包含node属性
                    xmlBuilder.append("        <packagedElement xmi:type=\"uml:Activity\" xmi:id=\"")
                            .append(totalActivityId)
                            .append("\" name=\"TotalProcessSystemProcess\" node=\"")
                            .append(totalNodeIds.toString())
                            .append("\" group=\"")
                            .append(totalId)
                            .append("\">\n");
                    
                    // 生成节点元素 - 起始节点
                    initialNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'shape=ellipse')]]").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < initialNodes.getLength(); i++) {
                        Element node = (Element) initialNodes.item(i);
                        String nodeId = "_Node_" + node.getAttribute("id");
                        xmlBuilder.append("            <node xmi:type=\"uml:InitialNode\" xmi:id=\"")
                                .append(nodeId)
                                .append("\" name=\"InitialNode\"/>\n");
                    }
                    
                    // 生成节点元素 - 操作节点
                    actionNodes = (NodeList) xpath.compile("//mxCell[@type='SwimmingLaneElement']").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < actionNodes.getLength(); i++) {
                        Element node = (Element) actionNodes.item(i);
                        String nodeId = "_Node_" + node.getAttribute("id");
                        String nodeValue = node.getAttribute("value");
                        xmlBuilder.append("            <node xmi:type=\"uml:OpaqueAction\" xmi:id=\"")
                                .append(nodeId)
                                .append("\" name=\"")
                                .append(nodeValue)
                                .append("\"/>\n");
                    }
                    
                    // 生成节点元素 - 结束节点
                    finalNodes = (NodeList) xpath.compile("//mxCell[@style[contains(.,'actFinal')]]").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < finalNodes.getLength(); i++) {
                        Element node = (Element) finalNodes.item(i);
                        String nodeId = "_Node_" + node.getAttribute("id");
                        xmlBuilder.append("            <node xmi:type=\"uml:ActivityFinalNode\" xmi:id=\"")
                                .append(nodeId)
                                .append("\" name=\"FinalNode\"/>\n");
                    }
                    
                    // 查找连接边（如果有连线才生成edge）
                    NodeList edges = (NodeList) xpath.compile("//mxCell[@edge='1']").evaluate(document, XPathConstants.NODESET);
                    for (int i = 0; i < edges.getLength(); i++) {
                        Element edge = (Element) edges.item(i);
                        String edgeId = "_Edge_" + edge.getAttribute("id");
                        String sourceId = "_Node_" + edge.getAttribute("source");
                        String targetId = "_Node_" + edge.getAttribute("target");
                        xmlBuilder.append("            <edge xmi:type=\"uml:ControlFlow\" xmi:id=\"")
                                .append(edgeId)
                                .append("\" source=\"")
                                .append(sourceId)
                                .append("\" target=\"")
                                .append(targetId)
                                .append("\"/>\n");
                    }
                    
                    xmlBuilder.append("        </packagedElement>\n");
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return xmlBuilder.toString();
    }

    // 生成ProcessNode:ProcessAnalyze Profile的独立方法
    // isTop: true表示顶层操作流分析图，false表示子图
    private String generateProcessAnalyzeProfile(String diagramId, String activityId, String nodeList, String sceneId, boolean isTop) {
        UmlData umlData1 = umlDataRepository.findFirstBySceneId(sceneId);
        String s = null;
        if (umlData1 != null){
            s = FragmentIdExtractor.extractBusinessBoundaryNodeId(umlData1.getContent());
        }else {
            s = null;
        }

        StringBuilder profileBuilder = new StringBuilder();
        profileBuilder.append("        <ProcessNode:ProcessAnalyze xmi:id=\"_ProcessAnalyze_")
                .append(diagramId)
                .append("\" nodeList=\"")
                .append(nodeList)
                .append("\" base_Activity=\"")
                .append(activityId)
                .append("\" relatedBusinessScenario=\"")
                .append(s)
                .append("\" isTop=\"")
                .append(isTop)
                .append("\"/>\n");
        return profileBuilder.toString();
    }

    // 生成ProcessNode:ProcessNode Profiles的独立方法
    // relatedProcessAnalyzeId: 该节点所属的操作流分析图的ProcessNode:ProcessAnalyze标签的xmi:id
    private String generateProcessNodeProfiles(String activityId, NodeList initialNodes, NodeList actionNodes, NodeList finalNodes, String relatedProcessAnalyzeId) {
        StringBuilder profilesBuilder = new StringBuilder();
        // 起始节点Profile
        for (int i = 0; i < initialNodes.getLength(); i++) {
            Element node = (Element) initialNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"")
                    .append("")
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\" relatedProcessAnalyze=\"")
                    .append(relatedProcessAnalyzeId)
                    .append("\"/>\n");
        }
        // 操作节点Profile
        for (int i = 0; i < actionNodes.getLength(); i++) {
            Element node = (Element) actionNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"_SystemUseCase_")
                    .append(node.getAttribute("id"))
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\" relatedProcessAnalyze=\"")
                    .append(relatedProcessAnalyzeId)
                    .append("\"/>\n");
        }
        // 结束节点Profile
        for (int i = 0; i < finalNodes.getLength(); i++) {
            Element node = (Element) finalNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"")
                    .append("")
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\" relatedProcessAnalyze=\"")
                    .append(relatedProcessAnalyzeId)
                    .append("\"/>\n");
        }
        return profilesBuilder.toString();
    }

    // 生成顶层图ProcessNode:ProcessNode Profiles的独立方法
    // 顶层图节点的relatedProcessAnalyze属性根据节点名称查找对应的子图ProcessAnalyze id
    private String generateProcessNodeProfilesForTopLevel(String activityId, NodeList initialNodes, NodeList actionNodes, NodeList finalNodes, Map<String, String> subDiagramNameToProcessAnalyzeIdMap) {
        StringBuilder profilesBuilder = new StringBuilder();
        // 起始节点Profile（起始节点不对应子图，relatedProcessAnalyze为空）
        for (int i = 0; i < initialNodes.getLength(); i++) {
            Element node = (Element) initialNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"")
                    .append("")
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\" relatedProcessAnalyze=\"")
                    .append("")
                    .append("\"/>\n");
        }
        // 操作节点Profile（根据节点名称查找对应的子图）
        for (int i = 0; i < actionNodes.getLength(); i++) {
            Element node = (Element) actionNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            String nodeValue = node.getAttribute("value");
            
            // 从节点名称中提取子图名称（例如："AO执行过程信息监控-重置" -> "AO执行过程信息监控"）
            String relatedProcessAnalyzeId = "";
            if (nodeValue != null && nodeValue.contains("-")) {
                String subDiagramName = nodeValue.substring(0, nodeValue.lastIndexOf("-"));
                relatedProcessAnalyzeId = subDiagramNameToProcessAnalyzeIdMap.getOrDefault(subDiagramName, "");
            }
            
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"_SystemUseCase_")
                    .append(node.getAttribute("id"))
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\" relatedProcessAnalyze=\"")
                    .append(relatedProcessAnalyzeId)
                    .append("\"/>\n");
        }
        // 结束节点Profile（结束节点不对应子图，relatedProcessAnalyze为空）
        for (int i = 0; i < finalNodes.getLength(); i++) {
            Element node = (Element) finalNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"")
                    .append("")
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\" relatedProcessAnalyze=\"")
                    .append("")
                    .append("\"/>\n");
        }
        return profilesBuilder.toString();
    }
    List<AssociationProfile> associationProfiles = new ArrayList<>();
    //<!-- association关系的Profile -->
    private static class AssociationProfile {
        String xmiId;
        String actor;
        String usecase;
        String base_Association;

        AssociationProfile(String xmiId, String actor, String usecase, String base_Association) {
            this.xmiId = xmiId;
            this.actor = actor;
            this.usecase = usecase;
            this.base_Association = base_Association;
        }
    }

    /**
     * 生成唯一ID（参考原Service的generateId逻辑，确保UML元素ID不重复）
     */
    private String generateUniqueId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }


    // 系统用户数据结构
    static class SystemUser {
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

    // 缓存SystemUserNode:SystemUser的name和xmi:id映射关系
    public static Map<String, String> systemUserCache = new HashMap<>();
    
    /**
     * 根据用户角色名称获取对应的SystemUserNode:SystemUser的xmi:id
     * @param roleName 用户角色名称
     * @return 对应的xmi:id，如果未找到则返回null
     */
    public String getSystemUserIdByName(String roleName) {
        return systemUserCache.get(roleName);
    }

}
