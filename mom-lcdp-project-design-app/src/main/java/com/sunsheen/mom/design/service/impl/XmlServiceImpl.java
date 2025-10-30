package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.RoleService;
import com.sunsheen.mom.design.service.XmlModelService;
import jakarta.annotation.Resource;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class XmlServiceImpl implements XmlModelService {
    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;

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

    @Override
    public String generateXmlModel() {
        return "";
    }
    @Override
    public String generateUmlModel(String sceneId){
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
            for (UseCaseDiagram useCaseDiagram : allBySceneId) {
                //创建系统用例主体的Package标签
                xmlBuilder.append("        <packagedElement xmi:type=\"uml:Package\" xmi:id=\"")
                        .append(useCaseDiagram.getId())
                        .append("\" name=\"")
                        .append(useCaseDiagram.getName())
                        .append("\">\n");
                if (!sceneUnits.isEmpty()){
                    for (SceneUnit sceneUnit : sceneUnits) {
                        if (sceneUnit.getName().equals(useCaseDiagram.getName())){
                            String userRole = sceneUnit.getUserRole();
                            //生成参与者的Package标签
                            //<packagedElement xmi:type="uml:Actor" xmi:id="_pa1S8MaOEe-AKMMoUTzQMA" name="计划员"/>
                            if (userRole != null && !userRole.isEmpty()) {
                                xmlBuilder.append("            <packagedElement xmi:type=\"uml:Actor\" xmi:id=\"")
                                        .append(sceneUnit.getId())
                                        .append("\" name=\"")
                                        .append(userRole)
                                        .append("\"/>\n");
                            }
                        }
                    }
                }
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
                                            // 生成一个包含所有关联的Association标签
                                            String associationId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";
                                            StringBuilder memberEndBuilder = new StringBuilder();
                                            List<String> ownedEndIds = new ArrayList<>();

                                            // 收集所有ownedEnd的ID
                                            for (int i = 0; i < systemUseCaseConfirms.size(); i++) {
                                                String ownedEndId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";
                                                ownedEndIds.add(ownedEndId);
                                                memberEndBuilder.append(ownedEndId).append(" ");
                                            }
                                            // 添加参与者ownedEnd的ID
                                            String actorOwnedEndId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";
                                            memberEndBuilder.append(actorOwnedEndId);

                                            xmlBuilder.append("            <packagedElement xmi:type=\"uml:Association\" xmi:id=\"")
                                                    .append(associationId)
                                                    .append("\" memberEnd=\"")
                                                    .append(memberEndBuilder.toString())
                                                    .append("\">\n");

                                            // 为每个SystemUseCaseConfirm生成ownedEnd
                                            for (int i = 0; i < systemUseCaseConfirms.size(); i++) {
                                                SystemUseCaseConfirm systemUseCaseConfirm = systemUseCaseConfirms.get(i);
                                                xmlBuilder.append("                <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"")
                                                        .append(ownedEndIds.get(i))
                                                        .append("\" name=\"")
                                                        .append(systemUseCaseConfirm.getName())
                                                        .append("\" type=\"")
                                                        .append(systemUseCaseConfirm.getId())
                                                        .append("\" association=\"")
                                                        .append(associationId)
                                                        .append("\"/>\n");
                                            }
                                            // 为参与者生成ownedEnd
                                            xmlBuilder.append("                <ownedEnd xmi:type=\"uml:Property\" xmi:id=\"")
                                                    .append(actorOwnedEndId)
                                                    .append("\" name=\"")
                                                    .append(userRole)
                                                    .append("\" type=\"")
                                                    .append(sceneUnit.getId())
                                                    .append("\" association=\"")
                                                    .append(associationId)
                                                    .append("\"/>\n");

                                            xmlBuilder.append("            </packagedElement>\n");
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
                if (!systemUseCaseConfirms.isEmpty()){
                    for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
                        String classId = "_" + java.util.UUID.randomUUID().toString().replace("-", "") + "AQ";
                        xmlBuilder.append("            <packagedElement xmi:type=\"uml:Class\" xmi:id=\"")
                                .append(classId)
                                .append("\" name=\"UseCaseMappingfor")
                                .append(systemUseCaseConfirm.getName())
                                .append("\"/>\n");
                    }
                }
                xmlBuilder.append("        </packagedElement>\n");
            }
        }

        xmlBuilder.append("    </uml:Model>\n");
        //生成系统用户的Profile
        //<SystemUserNode:SystemUser xmi:id="_OLCOwPQKEe-7wbFJdx1nvg" name="计划员" base_Actor="_ucedUMaNEe-AKMMoUTzQMA"/>
        //base_Actor为"_Role_" + role1.getId()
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
        xmlBuilder.append("</xmi:XMI>");

        return xmlBuilder.toString();
    }





}
