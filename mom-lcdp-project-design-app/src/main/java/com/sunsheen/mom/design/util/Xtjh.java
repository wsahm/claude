package com.sunsheen.mom.design.util;

import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.UseCase;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.impl.XmlServiceImpl;
import com.sunsheen.mom.design.util.UmlLifelineGenerator;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.*;
import java.util.stream.Collectors;

// ... existing code ...
@Component
public class Xtjh {

    @Autowired
    private SceneUnitRepository sceneUnitRepository;

    @Autowired
    private BusinessUseCaseRepository businessUseCaseRepository;

    @Resource
    private SystemInteractiveTimeDiagramRepository systemInteractiveTimeDiagramRepository;

    @Autowired
    private UseCaseDiagramRepository useCaseDiagramRepository;

    @Autowired
    private SystemUseCaseConfirmRepository systemUseCaseConfirmRepository;
    public StringBuilder stringBuilderP = new StringBuilder();
    public String xtjh(String sceneId){
        StringBuilder xmlBuilder = new StringBuilder();
        //用场景id查询出系统用例图
        List<String> useCaseIds = new ArrayList<>();
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);
        for (UseCaseDiagram useCaseDiagram : bySceneId) {
            String diagramContent = useCaseDiagram.getDiagramContent();
            // 提取用例ID
            List<String> extractedUseCaseIds = extractUseCaseIdsFromXml(diagramContent);
            useCaseIds.addAll(extractedUseCaseIds);
        }

        ArrayList<SystemUseCaseConfirm> systemUseCaseConfirms = new ArrayList<>();
        for (String useCaseId : useCaseIds) {
            SystemUseCaseConfirm byItemId = systemUseCaseConfirmRepository.findByItemId(useCaseId);
            systemUseCaseConfirms.add(byItemId);
        }

        for (SystemUseCaseConfirm systemUseCaseConfirm : systemUseCaseConfirms) {
            // 添加null检查，防止空指针异常
            if (systemUseCaseConfirm == null) {
                continue; // 如果当前元素为null，则跳过当前循环
            }
            String systemUseCaseId = systemUseCaseConfirm.getId();
            String name = systemUseCaseConfirm.getName();
            SystemInteractiveTimeDiagram systemInteractiveTimeDiagrams = systemInteractiveTimeDiagramRepository.findBySystemUseCaseId(systemUseCaseId);
            // 添加null检查，防止空指针异常
            if (systemInteractiveTimeDiagrams == null) {
                continue; // 如果没有找到对应的SystemInteractiveTimeDiagram，则跳过当前循环
            }
            String content = systemInteractiveTimeDiagrams.getContent();
            //系统交互图的UML Interaction：
            String interactionId = generateId();
            xmlBuilder.append("            <packagedElement xmi:type=\"uml:Interaction\" xmi:id=\"")
                    .append(interactionId)
                    .append("\" name=\"")
                    .append(name)
                    .append("\">\n");
            //Map<String, String> lifelineInfo = getLifelineInfo(content);
            //基础对象定义
            Map<String, Object> user = UmlLifelineGenerator.generateLifelineTags(content);
            Object xml = user.get("xml");
            xmlBuilder.append(xml.toString());
            //用户的UML Profile：<SystemInteractObject:User xmi:id="_fJplMCyjEfCq7ahkgbv2Vg" name="计划员" base_Lifeline="_laRrMCyiEfCq7ahkgbv2Vg" associatedSystemUser="_1dG70CyFEfCol-aOgumWrw"/>
            Object userId = user.get("人员");
            String s = generateSystemInteractObjectUserTags(content, userId.toString());
            stringBuilderP.append(s);
            //UI页面的UML Profile：<SystemInteractObject:UIPage xmi:id="_hZe50CyjEfCq7ahkgbv2Vg" name="物料需求计划页面" base_Lifeline="_ygTGQCyiEfCq7ahkgbv2Vg" associatedPage="" associatedComponent=""/>
            Object ui = user.get("ui");
            stringBuilderP.append(generateSystemInteractObjectUIPageTags(content, ui.toString()));
            //中台服务的UML Profile：<SystemInteractObject:MiddlePlatformService xmi:id="_m3WQsCyjEfCq7ahkgbv2Vg" name="中台服务" base_Lifeline="_2CnWcCyiEfCq7ahkgbv2Vg" displayName="中台服务"/>
            String ztid = user.get("中台服务").toString();
            stringBuilderP.append(generateSystemInteractObjectMiddleServiceTags(content, ztid));
            //后台服务的UML Profile：<SystemInteractObject:EntityObject xmi:id="_ro234CyjEfCq7ahkgbv2Vg" name="物料需求计划" base_Lifeline="_7HT_YCyiEfCq7ahkgbv2Vg" keywords="" associatedEntity=""/>
            String htid = user.get("后台服务").toString();
            stringBuilderP.append(generateSystemInteractObjectEntityObjectTags(content, htid));
            xmlBuilder.append("            </packagedElement>\n");

        }
        return xmlBuilder.toString();
    }

    // 获取lifeline信息的方法
    private Map<String, String> getLifelineInfo(String content) {
        Map<String, String> lifelineInfo = new HashMap<>();

        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));

            // 获取所有mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty()) {

                    // 生成lifeline的xmi:id
                    String lifelineId = "_Lifeline_" + UmlLifelineGenerator.generateId();
                    lifelineInfo.put(value, lifelineId);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lifelineInfo;
    }

    // 生成SystemInteractObject:User标签的方法
    private String generateSystemInteractObjectUserTags(String content, String interactionId) {
        StringBuilder result = new StringBuilder();
        Map<String, String> systemUserCache = XmlServiceImpl.systemUserCache;
        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));

            // 获取所有mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            // 用于存储已处理的lifeline名称，避免重复
            List<String> processedLifelines = new ArrayList<>();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                // 同时检查是否包含participant=umlActor，这表示是人员类型的lifeline
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        style.contains("participant=umlActor") && // 只处理人员类型（umlActor）
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {
                    String s = systemUserCache.get(value);
                    // 进一步过滤，排除明显不是人员的项
                    if (!isNonPersonEntity(value)) {
                        // 生成SystemInteractObject:User标签
                        result.append("                <SystemInteractObject:User xmi:id=\"")
                                .append("_" + generateId())
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(interactionId)
                                .append("\" associatedSystemUser=\"")
                                .append(s)
                                .append("\"/>\n");

                        // 记录已处理的lifeline名称
                        processedLifelines.add(value);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }

    // 生成SystemInteractObject:UIPage标签的方法
    private String generateSystemInteractObjectUIPageTags(String content, String lifelineInfo) {
        StringBuilder result = new StringBuilder();

        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));

            // 获取所有mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            // 用于存储已处理的lifeline名称，避免重复
            List<String> processedLifelines = new ArrayList<>();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 只处理包含"页面"关键字的lifeline
                    if (value.contains("页面")) {


                        // 生成SystemInteractObject:UIPage标签
                        result.append("                <SystemInteractObject:UIPage xmi:id=\"")
                                .append("_" + generateId())
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineInfo)
                                .append("\" associatedPage=\"\" associatedComponent=\"\"/>\n");

                        // 记录已处理的lifeline名称
                        processedLifelines.add(value);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }

    // 生成SystemInteractObject:MiddleService标签的方法
    private String generateSystemInteractObjectMiddleServiceTags(String content, String lifelineInfo) {
        StringBuilder result = new StringBuilder();

        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));

            // 获取所有mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            // 用于存储已处理的lifeline名称，避免重复
            List<String> processedLifelines = new ArrayList<>();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 只处理包含"中台服务"关键字的lifeline
                    if (value.contains("中台服务")) {

                        // 生成SystemInteractObject:MiddleService标签
                        result.append("                <SystemInteractObject:MiddleService xmi:id=\"")
                                .append("_" + generateId())
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineInfo)
                                .append("\"/>\n");

                        // 记录已处理的lifeline名称
                        processedLifelines.add(value);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }

    // 生成SystemInteractObject:EntityObject标签的方法（后台服务）
    private String generateSystemInteractObjectEntityObjectTags(String content, String lifelineInfo) {
        StringBuilder result = new StringBuilder();

        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));

            // 获取所有mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            // 用于存储已处理的lifeline名称，避免重复
            List<String> processedLifelines = new ArrayList<>();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 只处理包含"后台服务"关键字的lifeline
                    if (value.contains("后台服务")) {


                        // 生成SystemInteractObject:EntityObject标签
                        result.append("                <SystemInteractObject:EntityObject xmi:id=\"")
                                .append("_" + generateId())
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineInfo)
                                .append("\" keywords=\"\" associatedEntity=\"\"/>\n");

                        // 记录已处理的lifeline名称
                        processedLifelines.add(value);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }

    // 判断是否为非人员实体
    private boolean isNonPersonEntity(String value) {
        // 定义明显的非人员实体关键词
        String[] nonPersonKeywords = {"页面", "服务", "接口", "数据库", "系统", "模块", "组件"};

        for (String keyword : nonPersonKeywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    // 生成ID的辅助方法
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    // 新增方法：从XML中提取用例ID
    private List<String> extractUseCaseIdsFromXml(String diagramContent) {
        List<String> useCaseIds = new ArrayList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(diagramContent)));

            // 查找所有mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String style = cellElement.getAttribute("style");
                String parentId = cellElement.getAttribute("parent");

                // 检查是否为用例元素（通常具有ellipse样式且parent为1）
                if (style != null && style.contains("ellipse") &&
                        style.contains("whiteSpace=wrap") && "1".equals(parentId)) {

                    String useCaseId = cellElement.getAttribute("id");
                    if (useCaseId != null && !useCaseId.isEmpty()) {
                        useCaseIds.add(useCaseId);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return useCaseIds;
    }

}
