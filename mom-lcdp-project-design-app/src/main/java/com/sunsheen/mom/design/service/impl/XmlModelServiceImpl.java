package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.service.XmlModelService;

import jakarta.annotation.Resource;

import org.springframework.stereotype.Service;
import java.util.List;

/**
 * XML 模型服务实现类
 * 提供生成 XML 模型和 UML 模型的功能
 */
@Service
public class XmlModelServiceImpl implements XmlModelService {

    @Resource
    private SceneRepository sceneRepository;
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
    public String generateUmlModel() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append(generateUmlModelHeader());
        xmlBuilder.append(generateUmlModelDefinition());
        xmlBuilder.append(generateUmlProfileTagDefinition());

        xmlBuilder.append(generateUmlModelTail());
        return xmlBuilder.toString();
    }

    /**
     * 生成 UML 模型头
     *
     * @return 返回 UML 模型头的 XML 字符串
     */
    private String generateUmlModelHeader() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xmlBuilder.append("<xmi:XMI xmi:version=\"20131001\" xmlns:xmi=\"http://www.omg.org/spec/XMI/20131001\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:BasicComponent=\"http://InterfacePrototype.Component/schemas/BasicComponent/_z2TPEVvUEfCcqazKh94ZLw/1\" xmlns:BusinessBoundaryNode=\"http://BusinessScenario/schemas/BusinessBoundaryNode/_X2lv8FckEfCptL6lKMCzJg/4\" xmlns:BusinessDataflowDiagram=\"http://EnterpriseModel/schemas/BusinessDataflowDiagram/_JcdosFckEfCptL6lKMCzJg/8\" xmlns:BusinessFlowDiagram=\"http://EnterpriseModel/schemas/BusinessFlowDiagram/_JcbMcFckEfCptL6lKMCzJg/8\" xmlns:BusinessObjectNode=\"http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0\" xmlns:BusinessRoleNode=\"http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0\" xmlns:BusinessRoleRelationships=\"http://DataModel.BusinessRole/schemas/BusinessRoleRelationships/_S3rT7Sy8EfCfD_nfswUzEA/0\" xmlns:BusinessScenarioNode=\"http://BusinessActivity/schemas/BusinessScenarioNode/_HGmmFC7LEfCqVsKRFCaAbg/0\" xmlns:BusinessScenarioRefinement=\"http://BusinessActivity/schemas/BusinessScenarioRefinement/_HGmmNS7LEfCqVsKRFCaAbg/0\" xmlns:BusinessScenarioRelationships=\"http://BusinessActivity/schemas/BusinessScenarioRelationships/_HGmmIS7LEfCqVsKRFCaAbg/0\" xmlns:BusinessScenarioUnitNode=\"http://BusinessScenarioUnit/schemas/BusinessScenarioUnitNode/_ZFkEgFckEfCptL6lKMCzJg/4\" xmlns:BusinessStateMachineNode=\"http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0\" xmlns:BusinessStateMachineRefinement=\"http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0\" xmlns:BusinessStateMachineRelationships=\"http://BusinessStateMachine/schemas/BusinessStateMachineRelationships/_EjgXRy7LEfCqVsKRFCaAbg/0\" xmlns:BusinessUseCaseNode=\"http://BusinessUseCase/schemas/BusinessUseCaseNode/_iJV9YC78EfCTVZ_zH2zXRg/1\" xmlns:BusinessUseCaseRelationships=\"http://BusinessUseCase/schemas/BusinessUseCaseRelationships/_iJXyqC78EfCTVZ_zH2zXRg/1\" xmlns:ComponentEventRelatioships=\"http://InterfacePrototype/schemas/ComponentEventRelatioships/_z2TPxlvUEfCcqazKh94ZLw/1\" xmlns:Container=\"http://InterfacePrototype/schemas/Container/_z2TO0FvUEfCcqazKh94ZLw/1\" xmlns:EnterpriseNode=\"http://EnterpriseModel/schemas/EnterpriseNode/_Jcfd4FckEfCptL6lKMCzJg/8\" xmlns:Entity=\"http://ConceptEntity/schemas/Entity/_l-vtAC7NEfCqVsKRFCaAbg/0\" xmlns:EntityObjectRefinement=\"http://ConceptEntity/schemas/EntityObjectRefinement/_l-wULi7NEfCqVsKRFCaAbg/0\" xmlns:EntityRelationships=\"http://ConceptEntity/schemas/EntityRelationships/_l-w7IC7NEfCqVsKRFCaAbg/0\" xmlns:Event=\"http://InterfacePrototype/schemas/Event/_z2TPg1vUEfCcqazKh94ZLw/1\" xmlns:EventUseCaseMapping=\"http://InterfacePrototype/schemas/EventUseCaseMapping/_z2TPuVvUEfCcqazKh94ZLw/1\" xmlns:InterfacePrototypeDiagram=\"http://InterfacePrototype/schemas/InterfacePrototypeDiagram/_z2TP01vUEfCcqazKh94ZLw/1\" xmlns:ModuleAndUseCaseRefinement=\"http://SystemModule/schemas/ModuleAndUseCaseRefinement/_cJMNm1ckEfCptL6lKMCzJg/4\" xmlns:RoleAndUserRefinement=\"http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0\" xmlns:SystemAndBusinessUseCaseRefinement=\"http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_1HRchS7WEfCRleNlM5zwAQ/0\" xmlns:SystemInteractObject=\"http://SystemInteraction/schemas/SystemInteractObject/_1Lp4M1vUEfCcqazKh94ZLw/5\" xmlns:SystemInteractTransition=\"http://SystemInteraction/schemas/SystemInteractTransition/_1Lp4W1vUEfCcqazKh94ZLw/5\" xmlns:SystemInteractionControl=\"http://SystemInteraction/schemas/SystemInteractionControl/_1Lp4eVvUEfCcqazKh94ZLw/5\" xmlns:SystemInteractionDiagram=\"http://SystemInteraction/schemas/SystemInteractionDiagram/_1Lp4oVvUEfCcqazKh94ZLw/5\" xmlns:SystemInteractionRefinement=\"http://SystemInteraction/schemas/SystemInteractionRefinement/_1Lp4llvUEfCcqazKh94ZLw/5\" xmlns:SystemModule=\"http://SystemModule/schemas/SystemModule/_cJLmg1ckEfCptL6lKMCzJg/4\" xmlns:SystemModuleRelationships=\"http://SystemModule/schemas/SystemModuleRelationships/_cJMNkFckEfCptL6lKMCzJg/4\" xmlns:SystemUseCaseNode=\"http://SystemUseCase/schemas/SystemUseCaseNode/_1HRcQC7WEfCRleNlM5zwAQ/0\" xmlns:SystemUseCaseRelationships=\"http://SystemUseCase/schemas/SystemUseCaseRelationships/_1HRceS7WEfCRleNlM5zwAQ/0\" xmlns:SystemUserNode=\"http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0\" xmlns:SystemUserRelationships=\"http://SystemUser/schemas/SystemUserRelationships/_1-MvMy7UEfCRDeTnjAkHVQ/0\" xmlns:UIPage=\"http://InterfacePrototype/schemas/UIPage/_z2NIM1vUEfCcqazKh94ZLw/1\" xmlns:UseCaseDetailedAnalyzeRefinement=\"http://BusinessScenario/schemas/UseCaseDetailedAnalyzeRefinement/_X2lwC1ckEfCptL6lKMCzJg/4\" xmlns:ecore=\"http://www.eclipse.org/emf/2002/Ecore\"\r\n" + //
                        "              xmlns:uml=\"http://www.omg.org/spec/UML/20131001\" xsi:schemaLocation=\"http://InterfacePrototype.Component/schemas/BasicComponent/_z2TPEVvUEfCcqazKh94ZLw/1 ../MOMRequirementProfile/InterfacePrototype.profile.uml#_z2TPElvUEfCcqazKh94ZLw http://BusinessScenario/schemas/BusinessBoundaryNode/_X2lv8FckEfCptL6lKMCzJg/4 ../MOMRequirementProfile/BusinessScenario.profile.uml#_X2lv8VckEfCptL6lKMCzJg http://EnterpriseModel/schemas/BusinessDataflowDiagram/_JcdosFckEfCptL6lKMCzJg/8 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_JcePwFckEfCptL6lKMCzJg http://EnterpriseModel/schemas/BusinessFlowDiagram/_JcbMcFckEfCptL6lKMCzJg/8 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_JcdBoFckEfCptL6lKMCzJg http://DataModel.BusinessObject/schemas/BusinessObjectNode/_S3o3oCy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3qs0Sy8EfCfD_nfswUzEA http://DataModel.BusinessRole/schemas/BusinessRoleNode/_S3rT5Cy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3rT5iy8EfCfD_nfswUzEA http://DataModel.BusinessRole/schemas/BusinessRoleRelationships/_S3rT7Sy8EfCfD_nfswUzEA/0 ../MOMRequirementProfile/DataModel.profile.uml#_S3rT7yy8EfCfD_nfswUzEA http://BusinessActivity/schemas/BusinessScenarioNode/_HGmmFC7LEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/BusinessActivity.profile.uml#_HGmmHC7LEfCqVsKRFCaAbg http://BusinessActivity/schemas/BusinessScenarioRefinement/_HGmmNS7LEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/BusinessActivity.profile.uml#_HGmmNy7LEfCqVsKRFCaAbg http://BusinessActivity/schemas/BusinessScenarioRelationships/_HGmmIS7LEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/BusinessActivity.profile.uml#_HGmmIy7LEfCqVsKRFCaAbg http://BusinessScenarioUnit/schemas/BusinessScenarioUnitNode/_ZFkEgFckEfCptL6lKMCzJg/4 ../MOMRequirementProfile/BusinessScenarioUnit.profile.uml#_ZFkEgVckEfCptL6lKMCzJg http://BusinessStateMachine/schemas/BusinessStateMachineNode/_EjgXNC7LEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXPC7LEfCqVsKRFCaAbg http://BusinessStateMachine/schemas/BusinessStateMachineRefinement/_EjgXUy7LEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXVS7LEfCqVsKRFCaAbg http://BusinessStateMachine/schemas/BusinessStateMachineRelationships/_EjgXRy7LEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/BusinessStateMachine.profile.uml#_EjgXSS7LEfCqVsKRFCaAbg http://BusinessUseCase/schemas/BusinessUseCaseNode/_iJV9YC78EfCTVZ_zH2zXRg/1 ../MOMRequirementProfile/BusinessUseCase.profile.uml#_iJXykC78EfCTVZ_zH2zXRg http://BusinessUseCase/schemas/BusinessUseCaseRelationships/_iJXyqC78EfCTVZ_zH2zXRg/1 ../MOMRequirementProfile/BusinessUseCase.profile.uml#_iJXyqS78EfCTVZ_zH2zXRg http://InterfacePrototype/schemas/ComponentEventRelatioships/_z2TPxlvUEfCcqazKh94ZLw/1 ../MOMRequirementProfile/InterfacePrototype.profile.uml#_z2TPx1vUEfCcqazKh94ZLw http://InterfacePrototype/schemas/Container/_z2TO0FvUEfCcqazKh94ZLw/1 ../MOMRequirementProfile/InterfacePrototype.profile.uml#_z2TO0VvUEfCcqazKh94ZLw http://EnterpriseModel/schemas/EnterpriseNode/_Jcfd4FckEfCptL6lKMCzJg/8 ../MOMRequirementProfile/EnterpriseModel.profile.uml#_JcgE8FckEfCptL6lKMCzJg http://ConceptEntity/schemas/Entity/_l-vtAC7NEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/ConceptEntity.profile.uml#_l-wUEC7NEfCqVsKRFCaAbg http://ConceptEntity/schemas/EntityObjectRefinement/_l-wULi7NEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/ConceptEntity.profile.uml#_l-wUMC7NEfCqVsKRFCaAbg http://ConceptEntity/schemas/EntityRelationships/_l-w7IC7NEfCqVsKRFCaAbg/0 ../MOMRequirementProfile/ConceptEntity.profile.uml#_l-w7Ii7NEfCqVsKRFCaAbg http://InterfacePrototype/schemas/Event/_z2TPg1vUEfCcqazKh94ZLw/1 ../MOMRequirementProfile/InterfacePrototype.profile.uml#_z2TPhFvUEfCcqazKh94ZLw http://InterfacePrototype/schemas/EventUseCaseMapping/_z2TPuVvUEfCcqazKh94ZLw/1 ../MOMRequirementProfile/InterfacePrototype.profile.uml#_z2TPulvUEfCcqazKh94ZLw http://InterfacePrototype/schemas/InterfacePrototypeDiagram/_z2TP01vUEfCcqazKh94ZLw/1 ../MOMRequirementProfile/InterfacePrototype.profile.uml#_z2TP1FvUEfCcqazKh94ZLw http://SystemModule/schemas/ModuleAndUseCaseRefinement/_cJMNm1ckEfCptL6lKMCzJg/4 ../MOMRequirementProfile/SystemModule.profile.uml#_cJMNnFckEfCptL6lKMCzJg http://SystemUser/schemas/RoleAndUserRefinement/_1-MvRy7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvSS7UEfCRDeTnjAkHVQ http://SystemUseCase/schemas/SystemAndBusinessUseCaseRefinement/_1HRchS7WEfCRleNlM5zwAQ/0 ../MOMRequirementProfile/SystemUseCase.profile.uml#_1HRchy7WEfCRleNlM5zwAQ http://SystemInteraction/schemas/SystemInteractObject/_1Lp4M1vUEfCcqazKh94ZLw/5 ../MOMRequirementProfile/SystemInteraction.profile.uml#_1Lp4NFvUEfCcqazKh94ZLw http://SystemInteraction/schemas/SystemInteractTransition/_1Lp4W1vUEfCcqazKh94ZLw/5 ../MOMRequirementProfile/SystemInteraction.profile.uml#_1Lp4XFvUEfCcqazKh94ZLw http://SystemInteraction/schemas/SystemInteractionControl/_1Lp4eVvUEfCcqazKh94ZLw/5 ../MOMRequirementProfile/SystemInteraction.profile.uml#_1Lp4elvUEfCcqazKh94ZLw http://SystemInteraction/schemas/SystemInteractionDiagram/_1Lp4oVvUEfCcqazKh94ZLw/5 ../MOMRequirementProfile/SystemInteraction.profile.uml#_1Lp4olvUEfCcqazKh94ZLw http://SystemInteraction/schemas/SystemInteractionRefinement/_1Lp4llvUEfCcqazKh94ZLw/5 ../MOMRequirementProfile/SystemInteraction.profile.uml#_1Lp4l1vUEfCcqazKh94ZLw http://SystemModule/schemas/SystemModule/_cJLmg1ckEfCptL6lKMCzJg/4 ../MOMRequirementProfile/SystemModule.profile.uml#_cJLmhFckEfCptL6lKMCzJg http://SystemModule/schemas/SystemModuleRelationships/_cJMNkFckEfCptL6lKMCzJg/4 ../MOMRequirementProfile/SystemModule.profile.uml#_cJMNkVckEfCptL6lKMCzJg http://SystemUseCase/schemas/SystemUseCaseNode/_1HRcQC7WEfCRleNlM5zwAQ/0 ../MOMRequirementProfile/SystemUseCase.profile.uml#_1HRcSC7WEfCRleNlM5zwAQ http://SystemUseCase/schemas/SystemUseCaseRelationships/_1HRceS7WEfCRleNlM5zwAQ/0 ../MOMRequirementProfile/SystemUseCase.profile.uml#_1HRcey7WEfCRleNlM5zwAQ http://SystemUser/schemas/SystemUserNode/_1-MvJC7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvLC7UEfCRDeTnjAkHVQ http://SystemUser/schemas/SystemUserRelationships/_1-MvMy7UEfCRDeTnjAkHVQ/0 ../MOMRequirementProfile/SystemUser.profile.uml#_1-MvNS7UEfCRDeTnjAkHVQ http://InterfacePrototype/schemas/UIPage/_z2NIM1vUEfCcqazKh94ZLw/1 ../MOMRequirementProfile/InterfacePrototype.profile.uml#_z2NINFvUEfCcqazKh94ZLw http://BusinessScenario/schemas/UseCaseDetailedAnalyzeRefinement/_X2lwC1ckEfCptL6lKMCzJg/4 ../MOMRequirementProfile/BusinessScenario.profile.uml#_X2lwDFckEfCptL6lKMCzJg\">\n");
        return xmlBuilder.toString();
    }

    /**
     * 生成 UML 模型尾
     *
     * @return 返回 UML 模型尾的 XML 字符串
     */
    private String generateUmlModelTail() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("</xmi:XMI>\n");
        return xmlBuilder.toString();
    }

    /**
     * 生成 UML 模型定义
     *
     * @return 返回 UML 模型定义的 XML 字符串
     */
    private String generateUmlModelDefinition() {
        // 获取场景列表
        List<Scene> scenes = sceneRepository.findAll();
        StringBuilder xmlBuilder = new StringBuilder();

        // 生成根节点，使用第一个场景名或默认名
        if (!scenes.isEmpty()) {
            // 遍历所有场景并生成对应的XML元素
            for (Scene scene : scenes) {
                xmlBuilder.append("  <uml:Model xmi:id=\"")
                .append(scene.getId())
                .append("\" name=\"")
                .append(escapeXml(scene.getName()))
                .append("\">\n");

                // 系统用例Package定义
                xmlBuilder.append(generateSystemUseCasePackage());
                // 关闭根节点
                xmlBuilder.append("  </uml:Model>\n");
            }
        } else {
            xmlBuilder.append("  <uml:Model xmi:id=\"uml:id\" name=\"UML_Model\">\n");
            // 关闭根节点
            xmlBuilder.append("  </uml:Model>\n");
        }

        return xmlBuilder.toString();
    }

    // 添加XML特殊字符转义方法
    private String escapeXml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * 生成 UML Profile 标签元素定义
     *
     * @return 返回 UML Profile 标签元素定义的 XML 字符串
     */
    private String generateUmlProfileTagDefinition() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append(generateSystemUseCaseActorProfileDefinition());
        xmlBuilder.append(generateSystemUseCaseProfileDefinition());
        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例 Package
     *
     * @return 返回系统用例 Package 的 XML 字符串
     */
    private String generateSystemUseCasePackage() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("    <!-- 系统用例Package -->\n");
        xmlBuilder.append("    <packagedElement xmi:type=\"uml:Package\" name=\"SystemUseCase\" visibility=\"public\">\n");

        xmlBuilder.append("    </packagedElement\">\n");
        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例参与者 Profile 定义
     *
     * @return 返回系统用例参与者 Profile 定义的 XML 字符串
     */
    private String generateSystemUseCaseActorProfileDefinition() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<packagedElement xmi:type=\"uml:Actor\" name=\"SystemUseCaseActor\" visibility=\"public\">\n");
        return xmlBuilder.toString();
    }

    /**
     * 生成系统用例 Profile 定义
     *
     * @return 返回系统用例 Profile 定义的 XML 字符串
     */
    private String generateSystemUseCaseProfileDefinition() {
        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<packagedElement xmi:type=\"uml:UseCase\" name=\"SystemUseCase\" visibility=\"public\">\n");
        return xmlBuilder.toString();
    }
}