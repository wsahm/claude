package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.RoleService;
import com.sunsheen.mom.design.service.XmlModelService;
import com.sunsheen.mom.design.util.DrawioParser;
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
    private BusinessUseCaseRepository businessUseCaseRepository;

    @Autowired
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;

    @Autowired
    private RoleService roleService;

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

    public String generateXmlModel() {
        return "";
    }
    public String generateUmlModel(String sceneId) throws XPathExpressionException, ParserConfigurationException, IOException, SAXException {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<xmi:XMI xmi:version=\"2.1\" xmlns:uml=\"http://www.omg.org/spec/UML/20131001\" xmlns:xmi=\"http://www.omg.org/spec/XMI/20131001\">\n");
        xmlBuilder.append("    <uml:Model xmi:id=\"_model\" name=\"SampleModel\">\n");

        // 查询系统用例列表
        List<UseCaseDiagram> allBySceneId = useCaseDiagramRepository.findAllBySceneId(sceneId);
        //查询场景单元列表
        List<SceneUnit> sceneUnits = sceneUnitRepository.findBySceneId(sceneId);
        //场景单元的id集合
        ArrayList<String> sceneUnitIds = new ArrayList<>();
        //确认系统用例
        List<SystemUseCaseConfirm> systemUseCaseConfirms = null;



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
        if (!role.isEmpty()){
            for (Role role1 : role) {
                xmlBuilder.append("            <packagedElement xmi:type=\"uml:Actor\" xmi:id=\"")
                        .append("_Role_" + role1.getId())
                        .append("\" name=\"")
                        .append(role1.getName())
                        .append("\"/>\n");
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
                if (!businessUseCaseList.isEmpty()){
                    for (BusinessUseCase businessUseCase : businessUseCaseList) {
                        String businessUseCaseName = businessUseCase.getName();
                        // 判断条件：只有当businessUseCaseName等于useCaseDiagram.getName()时才继续处理
                        if (businessUseCaseName != null && businessUseCaseName.equals(useCaseDiagram.getName())) {
                            //用业务用例id查询确认用例：system_use_case_confirm
                            systemUseCaseConfirms = systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
                            if (!systemUseCaseConfirms.isEmpty()){
                                for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                                    //创建确认系统用例的Package标签
                                    xmlBuilder.append("            <packagedElement xmi:type=\"uml:UseCase\" xmi:id=\"")
                                            .append(systemUseCaseConfirm.getId())
                                            .append("\" name=\"")
                                            .append(systemUseCaseConfirm.getName())
                                            .append("\"/>\n");
                                }
                            }
                        }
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
                                        systemUseCaseConfirms =
                                                systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
                                        if (!systemUseCaseConfirms.isEmpty()) {
                                            // 为每个系统用例和参与者生成单独的Association
                                            for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                                                // 生成Association标签
                                                String associationId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";
                                                String actorProfileId = "_SystemUseCaseActor_" + sceneUnit.getId(); // 参与者Profile ID
                                                String usecaseProfileId = "_SystemUseCase_" + systemUseCaseConfirm.getId();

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
                                                        .append(systemUseCaseConfirm.getName())
                                                        .append("\" type=\"")
                                                        .append(systemUseCaseConfirm.getId())
                                                        .append("\" association=\"")
                                                        .append(associationId)
                                                        .append("\"/>\n");

                                                Association useCaseAssociation = new Association();
                                                useCaseAssociation.setId(useCaseOwnedEndId);
                                                useCaseAssociation.setAssociation(associationId);
                                                useCaseAssociation.setType(systemUseCaseConfirm.getId());
                                                useCaseAssociation.setXmitype("uml:Property");
                                                useCaseAssociation.setName(systemUseCaseConfirm.getName());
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
                if (!systemUseCaseConfirms.isEmpty()){
                    for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {

                        xmlBuilder.append("            <packagedElement xmi:type=\"uml:Class\" xmi:id=\"")
                                .append(systemUseCaseConfirm.getId()+"JH")
                                .append("\" name=\"UseCaseMappingfor")
                                .append(systemUseCaseConfirm.getName())
                                .append("\"/>\n");
                    }
                }
                xmlBuilder.append("        </packagedElement>\n");
            }
        }
        xmlBuilder.append("      <!-- 流程分析图的Package -->\n");
        String lcfx = lcfx(sceneId);
        xmlBuilder.append(lcfx);

        xmlBuilder.append("    </uml:Model>\n");
        //生成系统用户的Profile
        //<SystemUserNode:SystemUser xmi:id="_OLCOwPQKEe-7wbFJdx1nvg" name="计划员" base_Actor="_ucedUMaNEe-AKMMoUTzQMA"/>
        //base_Actor为"_Role_" + role1.getId()
        xmlBuilder.append("      <!-- 系统用户Profile -->\n");
        if(!role.isEmpty()){
            for (Role role1 : role) {
                xmlBuilder.append("    <SystemUserNode:SystemUser xmi:id=\"_SystemUser_")
                        .append(role1.getId())
                        .append("\" name=\"")
                        .append(role1.getName())
                        .append("\" base_Actor=\"_Role_")
                        .append(role1.getId())
                        .append("\"/>\n");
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
        if(!allBySceneId.isEmpty()) {
            for (UseCaseDiagram useCaseDiagram : allBySceneId) {
                String name = useCaseDiagram.getName();
                StringBuilder useCases = new StringBuilder();
                StringBuilder actors = new StringBuilder();
                StringBuilder associations = new StringBuilder();
                String base_Package = useCaseDiagram.getId();
                String sceneUnitId = null;
                for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                    //用业务用例id去查场景单元id
                    String businessUseCaseId = systemUseCaseConfirm.getBusinessUseCaseId();
                    Optional<BusinessUseCase> byId = businessUseCaseRepository.findById(businessUseCaseId);
                    BusinessUseCase businessUseCase = byId.get();
                    sceneUnitId = businessUseCase.getSceneUnitId();

                }
                if (!JHList.isEmpty()){
                    for (JH jh : JHList) {
                        // 检查当前JH对象是否属于当前用例图
                        boolean isBelongToCurrentDiagram = false;
                        if (!businessUseCaseList.isEmpty()) {
                            for (BusinessUseCase businessUseCase : businessUseCaseList) {
                                if (businessUseCase.getName() != null &&
                                        businessUseCase.getName().equals(useCaseDiagram.getName())) {
                                    // 获取该业务用例对应的确认用例
                                    List<SystemUseCaseConfirm> confirms =
                                            systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
                                    for (SystemUseCaseConfirm confirm : confirms) {
                                        if (confirm.getId().equals(jh.getId())) {
                                            isBelongToCurrentDiagram = true;
                                            break;
                                        }
                                    }
                                    if (isBelongToCurrentDiagram) break;
                                }
                            }
                        }

                        if (isBelongToCurrentDiagram) {
                            if (useCases.length() > 0) {
                                useCases.append(" ");
                            }
                            useCases.append("_SystemUseCase_").append(jh.getId());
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
                if (!associationList.isEmpty()) {
                    for (Association association : associationList) {
                        // 检查当前关联关系是否属于当前用例图
                        boolean isBelongToCurrentDiagram = false;
                        // 通过associationInfoList检查关联关系是否属于当前用例图
                        for (AssociationInfo info : associationInfoList) {
                            if (info.baseAssociationId.equals(association.getAssociation())) {
                                // 检查该关联信息是否属于当前用例图的参与者
                                if (!sceneUnits.isEmpty()) {
                                    for (SceneUnit sceneUnit : sceneUnits) {
                                        if (sceneUnit.getName().equals(useCaseDiagram.getName())) {
                                            String expectedActorId = "_SystemUseCaseActor_" + sceneUnit.getId();
                                            if (info.actorId.equals(expectedActorId)) {
                                                isBelongToCurrentDiagram = true;
                                                break;
                                            }
                                        }
                                    }
                                }
                                // 同时检查是否属于当前用例图的用例
                                if (isBelongToCurrentDiagram && !businessUseCaseList.isEmpty()) {
                                    boolean useCaseFound = false;
                                    for (BusinessUseCase businessUseCase : businessUseCaseList) {
                                        if (businessUseCase.getName() != null &&
                                                businessUseCase.getName().equals(useCaseDiagram.getName())) {
                                            List<SystemUseCaseConfirm> confirms =
                                                    systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
                                            for (SystemUseCaseConfirm confirm : confirms) {
                                                String expectedUsecaseProfileId = "_SystemUseCase_" + confirm.getId();
                                                if (info.usecaseId.equals(expectedUsecaseProfileId)) {
                                                    useCaseFound = true;
                                                    break;
                                                }
                                            }
                                            if (useCaseFound) break;
                                        }
                                    }
                                    if (!useCaseFound) {
                                        isBelongToCurrentDiagram = false;
                                    }
                                }
                                if (isBelongToCurrentDiagram) break;
                            }
                        }

                        if (isBelongToCurrentDiagram) {
                            if (associations.length() > 0) {
                                associations.append(" ");
                            }
                            associations.append(association.getAssociation());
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
                        .append(sceneUnitId)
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
        JHList.clear();
        for (UseCaseDiagram useCaseDiagram : allBySceneId) {
            if (!businessUseCaseList.isEmpty()){
                for (BusinessUseCase businessUseCase : businessUseCaseList) {
                    String businessUseCaseName = businessUseCase.getName();
                    // 判断条件：只有当businessUseCaseName等于useCaseDiagram.getName()时才继续处理
                    if (businessUseCaseName != null && businessUseCaseName.equals(useCaseDiagram.getName())) {
                        //用业务用例id查询确认用例：system_use_case_confirm
                        systemUseCaseConfirms = systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
                        if (!systemUseCaseConfirms.isEmpty()){
                            for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                                // 生成SystemUseCase Profile标签
                                xmlBuilder.append("    <SystemUseCaseNode:SystemUseCase xmi:id=\"_SystemUseCase_")
                                        .append(systemUseCaseConfirm.getId())
                                        .append("\" name=\"")
                                        .append(systemUseCaseConfirm.getName())
                                        .append("\" base_UseCase=\"")
                                        .append(systemUseCaseConfirm.getId())
                                        .append("\"/>\n");
                                JH jh = new JH();
                                jh.setId(systemUseCaseConfirm.getId());
                                jh.setName(systemUseCaseConfirm.getName());
                                jh.setBase_UseCase(systemUseCaseConfirm.getId());
                                JHList.add(jh);
                            }
                        }
                    }
                }
            }
        }
        //生成参与者的Profile
        //<SystemUseCaseNode:SystemUseCaseActor xmi:id="_BNOfEPQLEe-7wbFJdx1nvg" base_Actor="_pa1S8MaOEe-AKMMoUTzQMA" name="计划员" associatedSystemUser="_OLCOwPQKEe-7wbFJdx1nvg"/>
        //- `base_Actor`：指定该UML Profile元素节点关联的UML Actor节点的`xmi:id`
        //- `associatedSystemUser`：指定该参与者实际关联的系统用户，其值为`SystemUserNode:SystemUser`元素节点的`xmi:id`
        //- `name`：该参与者的名称
        xmlBuilder.append("      <!-- 系统用例参与者的Profile -->\n");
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
                    Canyuzhe canyuzhe = new Canyuzhe();
                    canyuzhe.setId("_SystemUseCaseActor_"+sceneUnit.getId());
                    canyuzhe.setName(userRole);
                    canyuzhe.setBase_Actor(sceneUnit.getId());
                    canyuzhe.setAssociatedSystemUser("_SystemUser_"+associatedRoleId);
                    cjzList.add(canyuzhe);
                }
            }
        }
        //生成association关系的Profile
        //<SystemUseCaseRelationships:SystemUseCaseAssociation xmi:id="_gQbWICyaEfCQvNVHTCjwAQ" actor="_EYPHQCyaEfCQvNVHTCjwAQ" usecase="_Uz1-ECyaEfCQvNVHTCjwAQ" base_Association="_TACeICyaEfCQvNVHTCjwAQ"/>
        //- *`actor`：该association关系中关联的参与者Profile（`SystemUseCaseNode:SystemUseCaseActor`）的id，唯一*
        //- *`usecase`：该association关系中关联的系统用例Profile（`SystemUseCaseNode:SystemUseCase`）的id，唯一*
        //- *`base_Association`：该Association Profile节点关联的UML Association节点id
        xmlBuilder.append("      <!-- association关系的Profile -->\n");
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
        }
        associationInfoList.clear();
        //生成统用例与业务用例精化关系（8.18更新）Profile
        //<SystemAndBusinessUseCaseRefinement:UseCaseMappig xmi:id="_O5I1cPQLEe-7wbFJdx1nvg" systemUseCase="_HijCYPQLEe-7wbFJdx1nvg" businessUseCase="_14KscMaFEe-GiosJiOFyEw" base_Class="_tMYAAMaQEe-jR_wgJuOUKA"/>
        //- `base_Class`：指定该Profile元素关联的UML Class元素节点，值为`<packagedElement xmi:type="uml:Class" />`元素节点的`xmi:id`
        //- ***`businessUseCase`：存在对应关系的业务用例，其值为UML 用例节点`<packagedElement xmi:type="uml:UseCase" />`的`xmi:id` （8.18更新）***
        //- `systemUseCase`：与指定活动对应的用例，其值为UML Profile节点`<SystemUseCaseNode:SystemUseCase />`的`xmi:id`数组，至少存在一个值
        xmlBuilder.append("      <!-- 生成统用例与业务用例精化关系（8.18更新）Profile -->\n");
        if (!systemUseCaseConfirms.isEmpty()){
            for (UseCaseDiagram useCaseDiagram : allBySceneId) {
                if (!businessUseCaseList.isEmpty()){
                    for (BusinessUseCase businessUseCase : businessUseCaseList) {
                        String businessUseCaseName = businessUseCase.getName();
                        // 判断条件：只有当businessUseCaseName等于useCaseDiagram.getName()时才继续处理
                        if (businessUseCaseName != null && businessUseCaseName.equals(useCaseDiagram.getName())) {
                            //用业务用例id查询确认用例：system_use_case_confirm
                            systemUseCaseConfirms = systemUseCaseConfirmRepository.findByBusinessUseCaseId(businessUseCase.getId());
                            if (!systemUseCaseConfirms.isEmpty()){
                                for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                                    String base_Class = systemUseCaseConfirm.getId()+"JH";
                                    String businessUseCaseNew = systemUseCaseConfirm.getId();
                                    String systemUseCase = null;
                                    for (JH jh : JHList) {
                                        if (jh.getBase_UseCase().equals(businessUseCaseNew)){
                                            systemUseCase = "_SystemUseCase_"+jh.getId();
                                        }
                                    }
                                    //创建确认系统用例的Package标签
                                    xmlBuilder.append("    <SystemAndBusinessUseCaseRefinement:UseCaseMappig xmi:id=\"")
                                            .append(UUID.randomUUID())
                                            .append("\" systemUseCase=\"")
                                            .append(systemUseCase)
                                            .append("\" businessUseCase=\"")
                                            .append(businessUseCaseNew)
                                            .append("\" base_Class=\"")
                                            .append(base_Class)
                                            .append("\"/>\n");
                                }
                            }
                        }
                    }
                }
            }
        }
        List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findAllBySceneId(sceneId);
        if (!useCaseDiagrams.isEmpty()) {
            for (UseCaseDiagram useCaseDiagram : useCaseDiagrams) {
                String id = useCaseDiagram.getId();
                // 操作流分析对象
                FlowDiagram byUseCaseDiagramId = flowDiagramRepository.findByUseCaseDiagramId(id);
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
                // 生成UML Profile - ProcessAnalyze
                xmlBuilder.append(generateProcessAnalyzeProfile(id, activityId, nodeIds.toString()));

                // 生成UML Profile - ProcessNode
                xmlBuilder.append("      <!-- 流程分析节点的Profile -->\n");
                xmlBuilder.append(generateProcessNodeProfiles(activityId,initialNodes, actionNodes, finalNodes));
            }
        }

        xmlBuilder.append("</xmi:XMI>");

        return xmlBuilder.toString();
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
        private String name;
        private String base_UseCase;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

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
        return xmlBuilder.toString();
    }

    // 生成ProcessNode:ProcessAnalyze Profile的独立方法
    private String generateProcessAnalyzeProfile(String diagramId, String activityId, String nodeList) {
        StringBuilder profileBuilder = new StringBuilder();
        profileBuilder.append("        <ProcessNode:ProcessAnalyze xmi:id=\"_ProcessAnalyze_")
                .append(diagramId)
                .append("\" nodeList=\"")
                .append(nodeList)
                .append("\" relatedBusinessScenario=\"\" base_Activity=\"")
                .append(activityId)
                .append("\"/>\n");
        return profileBuilder.toString();
    }

    // 生成ProcessNode:ProcessNode Profiles的独立方法
    private String generateProcessNodeProfiles(String activityId,NodeList initialNodes, NodeList actionNodes, NodeList finalNodes) {
        StringBuilder profilesBuilder = new StringBuilder();
        // 起始节点Profile
        for (int i = 0; i < initialNodes.getLength(); i++) {
            Element node = (Element) initialNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"")
                    .append(activityId)
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\"/>\n");
        }
        // 操作节点Profile
        for (int i = 0; i < actionNodes.getLength(); i++) {
            Element node = (Element) actionNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"")
                    .append(activityId)
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\"/>\n");
        }
        // 结束节点Profile
        for (int i = 0; i < finalNodes.getLength(); i++) {
            Element node = (Element) finalNodes.item(i);
            String nodeId = "_Node_" + node.getAttribute("id");
            profilesBuilder.append("        <ProcessNode:ProcessNode xmi:id=\"_ProcessNode_")
                    .append(node.getAttribute("id"))
                    .append("\" relatedSystemUseCase=\"")
                    .append(activityId)
                    .append("\" base_ActivityNode=\"")
                    .append(nodeId)
                    .append("\"/>\n");
        }
        return profilesBuilder.toString();
    }







}
