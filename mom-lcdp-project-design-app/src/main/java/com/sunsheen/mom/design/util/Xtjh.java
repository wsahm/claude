package com.sunsheen.mom.design.util;

import com.sunsheen.mom.design.pojo.entity.*;
import com.sunsheen.mom.design.pojo.entity.drawio.UseCase;
import com.sunsheen.mom.design.repository.*;
import com.sunsheen.mom.design.service.impl.GenerateConceptEntityPackage;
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
    
    @Autowired
    private DrawioParser drawioParser;
    
    public StringBuilder stringBuilderP = new StringBuilder();
    
    // 存储原始mxCell id到SystemInteractObject xmi:id的映射
    private Map<String, String> mxCellToSystemInteractObjectIdMap = new HashMap<>();
    
    // 存储 mxCell id（itemId）到 interactionId 的映射，供 GenerateSystem 使用
    public static Map<String, String> itemIdToInteractionIdMap = new HashMap<>();
    
    // 存储 mxCell id（itemId）到 SystemInteractionObjects ID列表的映射
    public static Map<String, List<String>> itemIdToSystemInteractionObjectsMap = new HashMap<>();
    
    // 存储 mxCell id（itemId）到 InteractionMessages ID列表的映射
    public static Map<String, List<String>> itemIdToInteractionMessagesMap = new HashMap<>();
    
    // 当前处理的 mxCellId，用于在生成标签时收集 ID
    private String currentMxCellId = null;
    public String xtjh(String sceneId){
        stringBuilderP.setLength(0);
        mxCellToSystemInteractObjectIdMap.clear(); // 清空映射
        itemIdToInteractionIdMap.clear(); // 清空 itemId 到 interactionId 的映射
        itemIdToSystemInteractionObjectsMap.clear(); // 清空 systemInteractionObjects 映射
        itemIdToInteractionMessagesMap.clear(); // 清空 interactionMessages 映射

        StringBuilder xmlBuilder = new StringBuilder();
        //用场景id查询出系统用例图
        List<UseCaseDiagram> bySceneId = useCaseDiagramRepository.findBySceneId(sceneId);

        // 使用与 XmlServiceImpl 相同的方式获取派生系统用例
        for (UseCaseDiagram useCaseDiagram : bySceneId) {
            String diagramContent = useCaseDiagram.getDiagramContent();
            // 通过 drawioParser 获取派生系统用例（与 XmlServiceImpl 一致）
            List<org.jdom2.Element> derivativeSystemUseCases = drawioParser.getDerivativeSystemUseCase(diagramContent);
            if (derivativeSystemUseCases == null) {
                continue;
            }
            
            for (org.jdom2.Element element : derivativeSystemUseCases) {
                String mxCellId = element.getAttributeValue("id"); // mxCell id，即 itemId
                String name = element.getAttributeValue("value");
                currentMxCellId = mxCellId; // 设置当前处理的 mxCellId
                
                // 初始化当前 mxCellId 的 ID 列表
                itemIdToSystemInteractionObjectsMap.put(mxCellId, new ArrayList<>());
                itemIdToInteractionMessagesMap.put(mxCellId, new ArrayList<>());
                
                // 用 mxCellId 查询 SystemUseCaseConfirm
                SystemUseCaseConfirm systemUseCaseConfirm = systemUseCaseConfirmRepository.findByItemId(mxCellId);
                if (systemUseCaseConfirm == null) {
                    // 如果数据库中没有记录，创建一个临时对象（与 XmlServiceImpl 保持一致）
                    systemUseCaseConfirm = new SystemUseCaseConfirm();
                    systemUseCaseConfirm.setId(mxCellId);
                    systemUseCaseConfirm.setName(name);
                }
                
                String systemUseCaseId = systemUseCaseConfirm.getId();
                String useCaseName = systemUseCaseConfirm.getName() != null ? systemUseCaseConfirm.getName() : name;
                
                // 查询时序图内容
                SystemInteractiveTimeDiagram systemInteractiveTimeDiagrams = systemInteractiveTimeDiagramRepository.findBySystemUseCaseId(systemUseCaseId);
                String content = null;
                if (systemInteractiveTimeDiagrams != null) {
                    content = systemInteractiveTimeDiagrams.getContent();
                }
                
                //系统交互图的UML Interaction：
                String interactionId = generateId();
                
                // 保存 mxCellId 到 interactionId 的映射，供 GenerateSystem 使用
                itemIdToInteractionIdMap.put(mxCellId, interactionId);
                
                xmlBuilder.append("            <packagedElement xmi:type=\"uml:Interaction\" xmi:id=\"")
                        .append(interactionId)
                        .append("\" name=\"")
                        .append(useCaseName)
                        .append("\">\n");
                
                // 如果有时序图内容，生成完整的 lifeline 和 message 标签
                if (content != null) {
                    // 预处理：收集coveredBy映射，并清空预生成的事件ID
                    preGeneratedSendEventIds.clear();
                    preGeneratedReceiveEventIds.clear();
                    Map<String, List<String>> mxCellToCoveredByMap = preCollectCoveredByMapping(content);
                    
                    // 生成lifeline标签（带coveredBy属性）
                    Map<String, String> user = UmlLifelineGenerator.generateLifelineTags(content, mxCellToCoveredByMap);
                    // 获取mxCell id到lifeline xmi:id的映射 - 这是关键！Profile标签的base_Lifeline必须使用这个映射中的ID
                    Map<String, String> mxCellToLifelineIdMap = UmlLifelineGenerator.getMxCellToLifelineIdMap();
                    String xml = user.get("xml");
                    xmlBuilder.append(xml);
                    
                    //用户的UML Profile - 传入正确的lifeline映射
                    String userTags = generateSystemInteractObjectUserTagsWithMapping(content, mxCellToLifelineIdMap, mxCellToSystemInteractObjectIdMap);
                    stringBuilderP.append(userTags);
                    
                    //UI页面的UML Profile - 传入正确的lifeline映射
                    String uiTags = generateSystemInteractObjectUIPageTagsWithMapping(content, mxCellToLifelineIdMap, mxCellToSystemInteractObjectIdMap);
                    stringBuilderP.append(uiTags);
                    
                    //中台服务的UML Profile - 传入正确的lifeline映射
                    String middleTags = generateSystemInteractObjectMiddleServiceTagsWithMapping(content, mxCellToLifelineIdMap, mxCellToSystemInteractObjectIdMap);
                    stringBuilderP.append(middleTags);
                    
                    //后台服务的UML Profile - 传入正确的lifeline映射
                    String backendTags = generateSystemInteractObjectBackendServiceTagsWithMapping(content, mxCellToLifelineIdMap, mxCellToSystemInteractObjectIdMap);
                    stringBuilderP.append(backendTags);
                    
                    //实体对象的UML Profile - 只有时序图中确实存在实体lifeline时才生成
                    String entityId = user.get("实体");
                    if (entityId != null && !entityId.isEmpty()) {
                        String entityTags = generateSystemInteractObjectEntityTagsWithMapping(content, mxCellToLifelineIdMap, mxCellToSystemInteractObjectIdMap);
                        stringBuilderP.append(entityTags);
                    }
                    
                    // 生成消息相关的标签，传入lifeline ID映射
                    String messageTags = generateMessageTags(content, interactionId, mxCellToSystemInteractObjectIdMap, mxCellToLifelineIdMap);
                    xmlBuilder.append(messageTags);
                }
                
                xmlBuilder.append("            </packagedElement>\n");
                currentMxCellId = null; // 清空当前处理的 mxCellId
            }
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
    private String generateSystemInteractObjectUserTags(String content, String interactionId, Map<String, String> mxCellIdMap) {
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
            
            // 获取mxCell id到lifeline xmi:id的映射
            Map<String, String> mxCellToLifelineIdMap = UmlLifelineGenerator.getMxCellToLifelineIdMap();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id"); // 获取原始mxCell id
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
                        // 生成唯一的SystemInteractObject xmi:id
                        String systemInteractObjectId = "_" + generateId();
                        
                        // 记录mxCell id到SystemInteractObject xmi:id的映射
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 获取对应的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.getOrDefault(mxCellId, interactionId);
                        
                        // 生成SystemInteractObject:User标签
                        result.append("                <SystemInteractObject:User xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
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
    private String generateSystemInteractObjectUIPageTags(String content, String lifelineInfo, Map<String, String> mxCellIdMap) {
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
            
            // 获取mxCell id到lifeline xmi:id的映射
            Map<String, String> mxCellToLifelineIdMap = UmlLifelineGenerator.getMxCellToLifelineIdMap();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id"); // 获取原始mxCell id
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 只处理包含"页面"关键字的lifeline
                    if (value.contains("页面")) {
                        // 生成唯一的SystemInteractObject xmi:id
                        String systemInteractObjectId = "_" + generateId();
                        
                        // 记录mxCell id到SystemInteractObject xmi:id的映射
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 获取对应的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.getOrDefault(mxCellId, lifelineInfo);

                        // 生成SystemInteractObject:UIPage标签
                        result.append("                <SystemInteractObject:UIPage xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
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
    private String generateSystemInteractObjectMiddleServiceTags(String content, String lifelineInfo, Map<String, String> mxCellIdMap) {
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
            
            // 获取mxCell id到lifeline xmi:id的映射
            Map<String, String> mxCellToLifelineIdMap = UmlLifelineGenerator.getMxCellToLifelineIdMap();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id"); // 获取原始mxCell id
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 只处理包含"中台服务"关键字的lifeline
                    if (value.contains("中台服务")) {
                        // 生成唯一的SystemInteractObject xmi:id
                        String systemInteractObjectId = "_" + generateId();
                        
                        // 记录mxCell id到SystemInteractObject xmi:id的映射
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 获取对应的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.getOrDefault(mxCellId, lifelineInfo);

                        // 生成SystemInteractObject:MiddleService标签
                        result.append("                <SystemInteractObject:MiddlePlatformService xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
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
    private String generateSystemInteractObjectEntityObjectTags(String content, String lifelineInfo, Map<String, String> mxCellIdMap) {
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
            
            // 获取mxCell id到lifeline xmi:id的映射
            Map<String, String> mxCellToLifelineIdMap = UmlLifelineGenerator.getMxCellToLifelineIdMap();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id"); // 获取原始mxCell id
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 只处理包含"后台服务"关键字的lifeline
                    if (value.contains("后台服务")) {
                        // 生成唯一的SystemInteractObject xmi:id
                        String systemInteractObjectId = "_" + generateId();
                        
                        // 记录mxCell id到SystemInteractObject xmi:id的映射
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 获取对应的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.getOrDefault(mxCellId, lifelineInfo);

                        // 生成SystemInteractObject:BackendService标签
                        result.append("                <SystemInteractObject:BackendService xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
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
    
    // 生成SystemInteractObject:EntityObject标签的方法（实体对象）
    private String generateSystemInteractObjectEntityTags(String content, String lifelineInfo, Map<String, String> mxCellIdMap) {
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
            
            // 获取mxCell id到lifeline xmi:id的映射
            Map<String, String> mxCellToLifelineIdMap = UmlLifelineGenerator.getMxCellToLifelineIdMap();

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id"); // 获取原始mxCell id
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 判断是否为实体类型：包含"实体"或以"-实体"结尾，且不包含其他服务类型关键字
                    boolean isEntityType = (value.contains("实体") || value.endsWith("-实体")) && 
                        !value.contains("后台服务") && 
                        !value.contains("中台服务") && 
                        !value.contains("页面") &&
                        !style.contains("participant=umlActor");
                    
                    if (isEntityType) {
                        // 生成唯一的SystemInteractObject xmi:id
                        String systemInteractObjectId = "_" + generateId();
                        
                        // 记录mxCell id到SystemInteractObject xmi:id的映射
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 获取对应的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.getOrDefault(mxCellId, lifelineInfo);
                        
                        // 查找 associatedEntity：去掉 "-实体" 后缀，从 entityCache 中查找对应的 Entity:Entity xmi:id
                        String entityName = value;
                        if (entityName.endsWith("-实体")) {
                            entityName = entityName.substring(0, entityName.length() - 3);
                        }
                        String associatedEntityId = GenerateConceptEntityPackage.entityCache.getOrDefault(entityName, "");

                        // 生成SystemInteractObject:EntityObject标签
                        result.append("                <SystemInteractObject:EntityObject xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
                                .append("\" keywords=\"\" associatedEntity=\"")
                                .append(associatedEntityId)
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

    // 判断是否为非人员实体
    private boolean isNonPersonEntity(String value) {
        // 定义明显的非人员实体关键词
        String[] nonPersonKeywords = {"页面", "服务", "接口", "数据库", "系统", "模块", "组件", "实体"};

        for (String keyword : nonPersonKeywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }

        return false;
    }
    
    // 新方法：使用正确的lifeline映射生成SystemInteractObject:User标签
    private String generateSystemInteractObjectUserTagsWithMapping(String content, Map<String, String> mxCellToLifelineIdMap, Map<String, String> mxCellIdMap) {
        StringBuilder result = new StringBuilder();
        Map<String, String> systemUserCache = XmlServiceImpl.systemUserCache;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            NodeList cellNodes = document.getElementsByTagName("mxCell");
            List<String> processedLifelines = new ArrayList<>();

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id");
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        style.contains("participant=umlActor") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {
                    String s = systemUserCache.get(value);
                    if (!isNonPersonEntity(value)) {
                        String systemInteractObjectId = "_" + generateId();
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 关键：从映射中获取正确的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.get(mxCellId);
                        if (lifelineXmiId == null || lifelineXmiId.isEmpty()) {
                            continue; // 跳过没有对应lifeline的元素
                        }
                        
                        // 收集 systemInteractObjectId 到映射中，供 SystemInteractionDiagram 使用
                        if (currentMxCellId != null) {
                            itemIdToSystemInteractionObjectsMap.computeIfAbsent(currentMxCellId, k -> new ArrayList<>()).add(systemInteractObjectId);
                        }

                        result.append("                <SystemInteractObject:User xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
                                .append("\" associatedSystemUser=\"")
                                .append(s != null ? s : "")
                                .append("\"/>\n");
                        processedLifelines.add(value);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }
    
    // 新方法：使用正确的lifeline映射生成SystemInteractObject:UIPage标签
    private String generateSystemInteractObjectUIPageTagsWithMapping(String content, Map<String, String> mxCellToLifelineIdMap, Map<String, String> mxCellIdMap) {
        StringBuilder result = new StringBuilder();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            NodeList cellNodes = document.getElementsByTagName("mxCell");
            List<String> processedLifelines = new ArrayList<>();

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id");
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {
                    // 判断是否为UIPage类型：包含"页面"但不包含"中台服务"和"后台服务"
                    if (value.contains("页面") && !value.contains("中台服务") && !value.contains("后台服务")) {
                        String systemInteractObjectId = "_" + generateId();
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 关键：从映射中获取正确的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.get(mxCellId);
                        if (lifelineXmiId == null || lifelineXmiId.isEmpty()) {
                            continue;
                        }
                        
                        // 收集 systemInteractObjectId 到映射中，供 SystemInteractionDiagram 使用
                        if (currentMxCellId != null) {
                            itemIdToSystemInteractionObjectsMap.computeIfAbsent(currentMxCellId, k -> new ArrayList<>()).add(systemInteractObjectId);
                        }

                        result.append("                <SystemInteractObject:UIPage xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
                                .append("\" associatedPage=\"\" associatedComponent=\"\"/>\n");
                        processedLifelines.add(value);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }
    
    // 新方法：使用正确的lifeline映射生成SystemInteractObject:MiddlePlatformService标签
    private String generateSystemInteractObjectMiddleServiceTagsWithMapping(String content, Map<String, String> mxCellToLifelineIdMap, Map<String, String> mxCellIdMap) {
        StringBuilder result = new StringBuilder();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            NodeList cellNodes = document.getElementsByTagName("mxCell");
            List<String> processedLifelines = new ArrayList<>();

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id");
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {
                    if (value.contains("中台服务")) {
                        String systemInteractObjectId = "_" + generateId();
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 关键：从映射中获取正确的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.get(mxCellId);
                        if (lifelineXmiId == null || lifelineXmiId.isEmpty()) {
                            continue;
                        }
                        
                        // 收集 systemInteractObjectId 到映射中，供 SystemInteractionDiagram 使用
                        if (currentMxCellId != null) {
                            itemIdToSystemInteractionObjectsMap.computeIfAbsent(currentMxCellId, k -> new ArrayList<>()).add(systemInteractObjectId);
                        }

                        result.append("                <SystemInteractObject:MiddlePlatformService xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
                                .append("\"/>\n");
                        processedLifelines.add(value);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }
    
    // 新方法：使用正确的lifeline映射生成SystemInteractObject:BackendService标签
    private String generateSystemInteractObjectBackendServiceTagsWithMapping(String content, Map<String, String> mxCellToLifelineIdMap, Map<String, String> mxCellIdMap) {
        StringBuilder result = new StringBuilder();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            NodeList cellNodes = document.getElementsByTagName("mxCell");
            List<String> processedLifelines = new ArrayList<>();

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id");
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {
                    if (value.contains("后台服务")) {
                        String systemInteractObjectId = "_" + generateId();
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 关键：从映射中获取正确的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.get(mxCellId);
                        if (lifelineXmiId == null || lifelineXmiId.isEmpty()) {
                            continue;
                        }
                        
                        // 收集 systemInteractObjectId 到映射中，供 SystemInteractionDiagram 使用
                        if (currentMxCellId != null) {
                            itemIdToSystemInteractionObjectsMap.computeIfAbsent(currentMxCellId, k -> new ArrayList<>()).add(systemInteractObjectId);
                        }

                        result.append("                <SystemInteractObject:BackendService xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
                                .append("\" keywords=\"\" associatedEntity=\"\"/>\n");
                        processedLifelines.add(value);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }
    
    // 新方法：使用正确的lifeline映射生成SystemInteractObject:EntityObject标签（实体）
    private String generateSystemInteractObjectEntityTagsWithMapping(String content, Map<String, String> mxCellToLifelineIdMap, Map<String, String> mxCellIdMap) {
        StringBuilder result = new StringBuilder();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            NodeList cellNodes = document.getElementsByTagName("mxCell");
            List<String> processedLifelines = new ArrayList<>();

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id");
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {
                    // 判断是否为实体类型
                    boolean isEntityType = (value.contains("实体") || value.endsWith("-实体")) && 
                        !value.contains("后台服务") && 
                        !value.contains("中台服务") && 
                        !value.contains("页面") &&
                        !style.contains("participant=umlActor");
                    
                    if (isEntityType) {
                        String systemInteractObjectId = "_" + generateId();
                        mxCellIdMap.put(mxCellId, systemInteractObjectId);
                        
                        // 关键：从映射中获取正确的lifeline xmi:id
                        String lifelineXmiId = mxCellToLifelineIdMap.get(mxCellId);
                        if (lifelineXmiId == null || lifelineXmiId.isEmpty()) {
                            continue;
                        }
                        
                        // 收集 systemInteractObjectId 到映射中，供 SystemInteractionDiagram 使用
                        if (currentMxCellId != null) {
                            itemIdToSystemInteractionObjectsMap.computeIfAbsent(currentMxCellId, k -> new ArrayList<>()).add(systemInteractObjectId);
                        }
                        
                        // 查找 associatedEntity：去掉 "-实体" 后缀，从 entityCache 中查找对应的 Entity:Entity xmi:id
                        String entityName = value;
                        if (entityName.endsWith("-实体")) {
                            entityName = entityName.substring(0, entityName.length() - 3);
                        }
                        String associatedEntityId = GenerateConceptEntityPackage.entityCache.getOrDefault(entityName, "");

                        result.append("                <SystemInteractObject:EntityObject xmi:id=\"")
                                .append(systemInteractObjectId)
                                .append("\" name=\"")
                                .append(value)
                                .append("\" base_Lifeline=\"")
                                .append(lifelineXmiId)
                                .append("\" keywords=\"\" associatedEntity=\"")
                                .append(associatedEntityId)
                                .append("\"/>\n");
                        processedLifelines.add(value);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }

    // 生成ID的辅助方法
    private String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }
    
    // 辅助方法：将元素ID解析到对应的生命线ID
    // 如果元素本身是生命线，返回其本身；否则通过父元素映射查找
    private String resolveToLifeline(String elementId, Map<String, String> childToParentMap, Set<String> lifelineIds) {
        if (elementId == null || elementId.isEmpty()) {
            return elementId;
        }
        // 如果元素本身就是生命线，直接返回
        if (lifelineIds.contains(elementId)) {
            return elementId;
        }
        // 否则查找父生命线
        String parentLifeline = childToParentMap.get(elementId);
        if (parentLifeline != null) {
            return parentLifeline;
        }
        // 找不到则返回原始ID
        return elementId;
    }
    
    // 辅助方法：递归查找元素所属的根生命线
    private String findRootLifeline(String elementId, Map<String, String> childToParentMap, Set<String> lifelineIds) {
        if (elementId == null || elementId.isEmpty()) {
            return null;
        }
        // 如果元素本身就是生命线，直接返回
        if (lifelineIds.contains(elementId)) {
            return elementId;
        }
        // 获取父元素
        String parent = childToParentMap.get(elementId);
        if (parent == null) {
            return null;
        }
        // 如果父元素是生命线，返回父元素
        if (lifelineIds.contains(parent)) {
            return parent;
        }
        // 否则递归查找
        return findRootLifeline(parent, childToParentMap, lifelineIds);
    }
    
    // 辅助方法：根据X坐标查找对应的生命线
    private String findLifelineByX(double x, Map<String, double[]> lifelineXRanges) {
        String bestMatch = null;
        double minDistance = Double.MAX_VALUE;
        
        for (Map.Entry<String, double[]> entry : lifelineXRanges.entrySet()) {
            double[] range = entry.getValue();
            double startX = range[0];
            double endX = range[1];
            double centerX = (startX + endX) / 2;
            
            // 计算坐标到生命线中心的距离
            double distance = Math.abs(x - centerX);
            
            // 如果坐标在生命线范围内，或者距离更近，则更新最佳匹配
            if (x >= startX && x <= endX) {
                return entry.getKey(); // 精确匹配
            } else if (distance < minDistance) {
                minDistance = distance;
                bestMatch = entry.getKey();
            }
        }
        
        return bestMatch;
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
                String type = cellElement.getAttribute("type");
                String style = cellElement.getAttribute("style");

                // 检查是否为衍生系统用例元素（type为derivative_system_use_case）
                if ("derivative_system_use_case".equals(type) &&
                        style != null && style.contains("ellipse") &&
                        style.contains("whiteSpace=wrap")) {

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
    
    // 新增方法：解析时序交互图并生成SystemInteractObject标签
    public String generateSystemInteractFromSequenceDiagram(String sequenceDiagramContent) {
        StringBuilder result = new StringBuilder();
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(sequenceDiagramContent)));
            
            // 解析所有生命线
            NodeList lifelineNodes = document.getElementsByTagName("mxCell");
            Map<String, String> lifelineMap = new HashMap<>();
            
            for (int i = 0; i < lifelineNodes.getLength(); i++) {
                Element element = (Element) lifelineNodes.item(i);
                String style = element.getAttribute("style");
                String value = element.getAttribute("value");
                String id = element.getAttribute("id");
                String vertex = element.getAttribute("vertex");
                
                // 检查是否为生命线节点
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") && 
                    value != null && !value.isEmpty()) {
                    String lifelineId = "_Lifeline_" + generateId();
                    lifelineMap.put(id, lifelineId);
                    
                    // 根据生命线名称确定类型并生成相应的SystemInteractObject标签
                    if (style.contains("participant=umlActor")) {
                        // 用户类型
                        result.append("    <SystemInteractObject:User xmi:id=\"")
                              .append("_" + generateId())
                              .append("\" name=\"")
                              .append(value)
                              .append("\" base_Lifeline=\"")
                              .append(lifelineId)
                              .append("\" associatedSystemUser=\"")
                              // 这里应该关联具体的系统用户ID
                              .append("\"/>\n");
                    } else if (value.contains("页面")) {
                        // UI页面类型
                        result.append("    <SystemInteractObject:UIPage xmi:id=\"")
                              .append("_" + generateId())
                              .append("\" name=\"")
                              .append(value)
                              .append("\" base_Lifeline=\"")
                              .append(lifelineId)
                              .append("\"/>\n");
                    } else if (value.contains("中台服务")) {
                        // 中台服务类型
                        result.append("    <SystemInteractObject:MiddlePlatformService xmi:id=\"")
                              .append("_" + generateId())
                              .append("\" name=\"")
                              .append(value)
                              .append("\" base_Lifeline=\"")
                              .append(lifelineId)
                              .append("\"/>\n");
                    } else if (value.contains("后台服务")) {
                        // 后台服务类型
                        result.append("    <SystemInteractObject:BackendService xmi:id=\"")
                              .append("_" + generateId())
                              .append("\" name=\"")
                              .append(value)
                              .append("\" base_Lifeline=\"")
                              .append(lifelineId)
                              .append("\"/>\n");
                    } else {
                        // 默认为实体对象
                        // 查找 associatedEntity：去掉 "-实体" 后缀，从 entityCache 中查找对应的 Entity:Entity xmi:id
                        String entityName = value;
                        if (entityName.endsWith("-实体")) {
                            entityName = entityName.substring(0, entityName.length() - 3);
                        }
                        String associatedEntityId = GenerateConceptEntityPackage.entityCache.getOrDefault(entityName, "");
                        
                        result.append("    <SystemInteractObject:EntityObject xmi:id=\"")
                              .append("_" + generateId())
                              .append("\" name=\"")
                              .append(value)
                              .append("\" base_Lifeline=\"")
                              .append(lifelineId)
                              .append("\" keywords=\"\" associatedEntity=\"")
                              .append(associatedEntityId)
                              .append("\"/>\n");
                    }
                }
            }
            
            // 解析所有消息
            NodeList edgeNodes = document.getElementsByTagName("mxCell");
            for (int i = 0; i < edgeNodes.getLength(); i++) {
                Element element = (Element) edgeNodes.item(i);
                String edge = element.getAttribute("edge");
                String source = element.getAttribute("source");
                String target = element.getAttribute("target");
                String value = element.getAttribute("value");
                
                // 检查是否为消息连接线
                if ("1".equals(edge) && source != null && target != null && value != null && !value.isEmpty()) {
                    String messageId = "_Message_" + generateId();
                    // 生成消息标签（SystemInteractTransition:SystemInteractionMessage）
                    result.append("    <SystemInteractTransition:SystemInteractionMessage xmi:id=\"")
                          .append(messageId)
                          .append("\" name=\"")
                          .append(value)
                          .append("\" source=\"")
                          // 需要根据source ID查找对应的lifeline ID
                          .append(lifelineMap.getOrDefault(source, source))
                          .append("\" target=\"")
                          // 需要根据target ID查找对应的lifeline ID
                          .append(lifelineMap.getOrDefault(target, target))
                          .append("\"/>\n");
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return result.toString();
    }
    
    // 定义生命线类型常量
    private static final String TYPE_USER = "User";
    private static final String TYPE_UI_PAGE = "UIPage";
    private static final String TYPE_MIDDLE_PLATFORM = "MiddlePlatformService";
    private static final String TYPE_BACKEND = "BackendService";
    private static final String TYPE_ENTITY = "EntityObject";
    
    /**
     * 预处理消息信息，收集mxCell id到fragment xmi:id列表的映射
     * 用于生成lifeline标签的coveredBy属性
     */
    private Map<String, List<String>> preCollectCoveredByMapping(String content) {
        Map<String, List<String>> mxCellToCoveredByMap = new HashMap<>();
        Map<String, String> childToParentLifelineMap = new HashMap<>();
        Set<String> lifelineIds = new HashSet<>();
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            
            NodeList cellNodes = document.getElementsByTagName("mxCell");
            
            // 第一次遍历：收集所有生命线ID
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element element = (Element) cellNodes.item(i);
                String id = element.getAttribute("id");
                String style = element.getAttribute("style");
                String vertex = element.getAttribute("vertex");
                
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline")) {
                    lifelineIds.add(id);
                }
            }
            
            // 第二次遍历：收集所有元素的父元素关系
            Map<String, String> childToParentMap = new HashMap<>();
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element element = (Element) cellNodes.item(i);
                String id = element.getAttribute("id");
                String parent = element.getAttribute("parent");
                
                if (parent != null && !parent.isEmpty() && !"0".equals(parent) && !"1".equals(parent)) {
                    childToParentMap.put(id, parent);
                }
            }
            
            // 构建子元素到生命线的映射（递归查找）
            for (String childId : childToParentMap.keySet()) {
                String lifelineId = findRootLifeline(childId, childToParentMap, lifelineIds);
                if (lifelineId != null) {
                    childToParentLifelineMap.put(childId, lifelineId);
                }
            }
            
            // 收集所有生命线的X坐标范围，用于根据坐标匹配生命线
            Map<String, double[]> lifelineXRanges = new HashMap<>();
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element element = (Element) cellNodes.item(i);
                String id = element.getAttribute("id");
                String style = element.getAttribute("style");
                String vertex = element.getAttribute("vertex");
                
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline")) {
                    NodeList geometryNodes = element.getElementsByTagName("mxGeometry");
                    if (geometryNodes.getLength() > 0) {
                        Element geometry = (Element) geometryNodes.item(0);
                        String xStr = geometry.getAttribute("x");
                        String widthStr = geometry.getAttribute("width");
                        if (!xStr.isEmpty()) {
                            double x = Double.parseDouble(xStr);
                            double width = widthStr.isEmpty() ? 100 : Double.parseDouble(widthStr);
                            lifelineXRanges.put(id, new double[]{x, x + width});
                        }
                    }
                }
            }
            
            // 第三次遍历：收集消息信息并生成fragment ID映射
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element element = (Element) cellNodes.item(i);
                String edge = element.getAttribute("edge");
                String source = element.getAttribute("source");
                String target = element.getAttribute("target");
                String value = element.getAttribute("value");
                String id = element.getAttribute("id");
                
                if ("1".equals(edge) && value != null && !value.isEmpty()) {
                    // 如果source/target属性为空，尝试通过sourcePoint/targetPoint坐标查找
                    String resolvedSource = source;
                    String resolvedTarget = target;
                    
                    if ((source == null || source.isEmpty()) || (target == null || target.isEmpty())) {
                        NodeList geometryNodes = element.getElementsByTagName("mxGeometry");
                        if (geometryNodes.getLength() > 0) {
                            Element geometry = (Element) geometryNodes.item(0);
                            NodeList pointNodes = geometry.getElementsByTagName("mxPoint");
                            
                            Double sourceX = null;
                            Double targetX = null;
                            
                            for (int j = 0; j < pointNodes.getLength(); j++) {
                                Element point = (Element) pointNodes.item(j);
                                String as = point.getAttribute("as");
                                String xStr = point.getAttribute("x");
                                
                                if ("sourcePoint".equals(as) && !xStr.isEmpty()) {
                                    sourceX = Double.parseDouble(xStr);
                                } else if ("targetPoint".equals(as) && !xStr.isEmpty()) {
                                    targetX = Double.parseDouble(xStr);
                                }
                            }
                            
                            if ((source == null || source.isEmpty()) && sourceX != null) {
                                resolvedSource = findLifelineByX(sourceX, lifelineXRanges);
                            }
                            if ((target == null || target.isEmpty()) && targetX != null) {
                                resolvedTarget = findLifelineByX(targetX, lifelineXRanges);
                            }
                        }
                    }
                    
                    // 解析source和target到生命线
                    String sourceLifeline = resolveToLifeline(resolvedSource, childToParentLifelineMap, lifelineIds);
                    String targetLifeline = resolveToLifeline(resolvedTarget, childToParentLifelineMap, lifelineIds);
                    
                    // 生成发送和接收事件的ID
                    String sendEventId = "_MessageSendEvent_" + generateId();
                    String receiveEventId = "_MessageReceiveEvent_" + generateId();
                    
                    // 将sendEventId添加到source生命线的coveredBy列表
                    mxCellToCoveredByMap.computeIfAbsent(sourceLifeline, k -> new ArrayList<>()).add(sendEventId);
                    
                    // 将receiveEventId添加到target生命线的coveredBy列表
                    mxCellToCoveredByMap.computeIfAbsent(targetLifeline, k -> new ArrayList<>()).add(receiveEventId);
                    
                    // 存储生成的ID以便后续使用
                    preGeneratedSendEventIds.put(id, sendEventId);
                    preGeneratedReceiveEventIds.put(id, receiveEventId);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return mxCellToCoveredByMap;
    }
    
    // 存储预先生成的事件ID
    private Map<String, String> preGeneratedSendEventIds = new HashMap<>();
    private Map<String, String> preGeneratedReceiveEventIds = new HashMap<>();
    
    // 新增方法：生成消息相关标签（Message、MessageOccurrenceSpecification、SystemInteractionMessage）
    private String generateMessageTags(String content, String interactionId, Map<String, String> mxCellToSystemInteractObjectIdMap, Map<String, String> mxCellToLifelineIdMap) {
        StringBuilder result = new StringBuilder();
        Map<String, String> messageIdMap = new HashMap<>(); // 存储消息ID映射
        Map<String, String> sendEventIdMap = new HashMap<>(); // 存储发送事件ID映射
        Map<String, String> receiveEventIdMap = new HashMap<>(); // 存储接收事件ID映射
        List<MessageInfo> messageInfos = new ArrayList<>(); // 存储消息信息
        Map<String, String> childToParentLifelineMap = new HashMap<>(); // 存储子元素到父生命线的映射
        Map<String, String> lifelineTypeMap = new HashMap<>(); // 存储生命线ID到类型的映射
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            
            // 先收集所有生命线信息（使用传入的mxCellToLifelineIdMap）
            NodeList lifelineNodes = document.getElementsByTagName("mxCell");
            Map<String, String> lifelineValueMap = new HashMap<>(); // 存储生命线ID到名称的映射
            Set<String> lifelineIds = new HashSet<>(); // 存储所有生命线ID
            
            for (int i = 0; i < lifelineNodes.getLength(); i++) {
                Element element = (Element) lifelineNodes.item(i);
                String id = element.getAttribute("id");
                String style = element.getAttribute("style");
                String vertex = element.getAttribute("vertex");
                String value = element.getAttribute("value");
                
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline")) {
                    lifelineValueMap.put(id, value);
                    lifelineIds.add(id);
                    
                    // 确定生命线类型
                    String lifelineType = determineLifelineType(style, value);
                    lifelineTypeMap.put(id, lifelineType);
                }
            }
            
            // 先收集所有生命线的X坐标范围，用于根据坐标匹配生命线
            Map<String, double[]> lifelineXRanges = new HashMap<>(); // mxCell id -> [startX, endX]
            for (int i = 0; i < lifelineNodes.getLength(); i++) {
                Element element = (Element) lifelineNodes.item(i);
                String id = element.getAttribute("id");
                String style = element.getAttribute("style");
                String vertex = element.getAttribute("vertex");
                
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline")) {
                    // 获取生命线的几何信息
                    NodeList geometryNodes = element.getElementsByTagName("mxGeometry");
                    if (geometryNodes.getLength() > 0) {
                        Element geometry = (Element) geometryNodes.item(0);
                        String xStr = geometry.getAttribute("x");
                        String widthStr = geometry.getAttribute("width");
                        if (!xStr.isEmpty()) {
                            double x = Double.parseDouble(xStr);
                            double width = widthStr.isEmpty() ? 100 : Double.parseDouble(widthStr);
                            lifelineXRanges.put(id, new double[]{x, x + width});
                        }
                    }
                }
            }
            
            // 收集所有子元素到父元素的映射（包括激活框等）
            Map<String, String> childToParentMap = new HashMap<>(); // 子元素到直接父元素的映射
            for (int i = 0; i < lifelineNodes.getLength(); i++) {
                Element element = (Element) lifelineNodes.item(i);
                String id = element.getAttribute("id");
                String parent = element.getAttribute("parent");
                
                // 记录所有元素的父元素关系
                if (parent != null && !parent.isEmpty() && !"0".equals(parent) && !"1".equals(parent)) {
                    childToParentMap.put(id, parent);
                }
            }
            
            // 构建子元素到生命线的映射（递归查找）
            for (String childId : childToParentMap.keySet()) {
                String lifelineId = findRootLifeline(childId, childToParentMap, lifelineIds);
                if (lifelineId != null) {
                    childToParentLifelineMap.put(childId, lifelineId);
                }
            }
            
            // 收集所有消息信息
            NodeList edgeNodes = document.getElementsByTagName("mxCell");
            int messageSequence = 1;
            for (int i = 0; i < edgeNodes.getLength(); i++) {
                Element element = (Element) edgeNodes.item(i);
                String edge = element.getAttribute("edge");
                String source = element.getAttribute("source");
                String target = element.getAttribute("target");
                String value = element.getAttribute("value");
                String id = element.getAttribute("id");
                
                if ("1".equals(edge) && value != null && !value.isEmpty()) {
                    MessageInfo messageInfo = new MessageInfo();
                    messageInfo.id = id;
                    
                    // 如果source/target属性为空，尝试通过sourcePoint/targetPoint坐标查找对应的生命线
                    String resolvedSource = source;
                    String resolvedTarget = target;
                    
                    if ((source == null || source.isEmpty()) || (target == null || target.isEmpty())) {
                        // 查找mxGeometry子元素中的sourcePoint和targetPoint
                        NodeList geometryNodes = element.getElementsByTagName("mxGeometry");
                        if (geometryNodes.getLength() > 0) {
                            Element geometry = (Element) geometryNodes.item(0);
                            NodeList pointNodes = geometry.getElementsByTagName("mxPoint");
                            
                            Double sourceX = null;
                            Double targetX = null;
                            
                            for (int j = 0; j < pointNodes.getLength(); j++) {
                                Element point = (Element) pointNodes.item(j);
                                String as = point.getAttribute("as");
                                String xStr = point.getAttribute("x");
                                
                                if ("sourcePoint".equals(as) && !xStr.isEmpty()) {
                                    sourceX = Double.parseDouble(xStr);
                                } else if ("targetPoint".equals(as) && !xStr.isEmpty()) {
                                    targetX = Double.parseDouble(xStr);
                                }
                            }
                            
                            // 根据坐标匹配生命线
                            if ((source == null || source.isEmpty()) && sourceX != null) {
                                resolvedSource = findLifelineByX(sourceX, lifelineXRanges);
                            }
                            if ((target == null || target.isEmpty()) && targetX != null) {
                                resolvedTarget = findLifelineByX(targetX, lifelineXRanges);
                            }
                        }
                    }
                    
                    // 如果source/target是子元素，追溯到父生命线
                    messageInfo.source = resolveToLifeline(resolvedSource, childToParentLifelineMap, lifelineIds);
                    messageInfo.target = resolveToLifeline(resolvedTarget, childToParentLifelineMap, lifelineIds);
                    messageInfo.value = value;
                    messageInfo.sequence = messageSequence++;
                    messageInfos.add(messageInfo);
                    
                    // 生成消息的UML ID
                    String messageUmlId = "_Message_" + generateId();
                    messageIdMap.put(id, messageUmlId);
                    
                    // 使用预先生成的发送和接收事件ID，以保持与coveredBy一致
                    String sendEventId = preGeneratedSendEventIds.getOrDefault(id, "_MessageSendEvent_" + generateId());
                    String receiveEventId = preGeneratedReceiveEventIds.getOrDefault(id, "_MessageReceiveEvent_" + generateId());
                    sendEventIdMap.put(id, sendEventId);
                    receiveEventIdMap.put(id, receiveEventId);
                }
            }
            
            // 生成fragment标签（MessageOccurrenceSpecification）
            // covered属性使用UmlLifelineGenerator生成的lifeline xmi:id
            for (MessageInfo messageInfo : messageInfos) {
                // 发送事件 - covered是源生命线的xmi:id
                String sendEventId = sendEventIdMap.get(messageInfo.id);
                String sourceCovered = mxCellToLifelineIdMap.getOrDefault(messageInfo.source, messageInfo.source);
                result.append("              <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"")
                      .append(sendEventId)
                      .append("\" name=\"")
                      .append(messageInfo.value)
                      .append("SendEvent\" covered=\"")
                      .append(sourceCovered)
                      .append("\" message=\"")
                      .append(messageIdMap.getOrDefault(messageInfo.id, messageInfo.id))
                      .append("\"/>\n");
                
                // 接收事件 - covered是目标生命线的xmi:id
                String receiveEventId = receiveEventIdMap.get(messageInfo.id);
                String targetCovered = mxCellToLifelineIdMap.getOrDefault(messageInfo.target, messageInfo.target);
                result.append("              <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"")
                      .append(receiveEventId)
                      .append("\" name=\"")
                      .append(messageInfo.value)
                      .append("ReceiveEvent\" covered=\"")
                      .append(targetCovered)
                      .append("\" message=\"")
                      .append(messageIdMap.get(messageInfo.id))
                      .append("\"/>\n");
            }
            
            // 生成message标签（uml:Message）
            for (MessageInfo messageInfo : messageInfos) {
                String sendEventId = sendEventIdMap.get(messageInfo.id);
                String receiveEventId = receiveEventIdMap.get(messageInfo.id);
                
                result.append("              <message xmi:type=\"uml:Message\" xmi:id=\"")
                      .append(messageIdMap.get(messageInfo.id))
                      .append("\" name=\"")
                      .append(messageInfo.value)
                      .append("\" receiveEvent=\"")
                      .append(receiveEventId)
                      .append("\" sendEvent=\"")
                      .append(sendEventId)
                      .append("\"/>\n");
            }
            
            // 为每个消息生成SystemInteractionMessage的xmi:id
            Map<String, String> messageToSystemInteractionIdMap = new HashMap<>();
            for (MessageInfo messageInfo : messageInfos) {
                String systemInteractionMsgId = "_" + generateId();
                messageToSystemInteractionIdMap.put(messageInfo.id, systemInteractionMsgId);
                
                // 收集 systemInteractionMsgId 到映射中，供 SystemInteractionDiagram 使用
                if (currentMxCellId != null) {
                    itemIdToInteractionMessagesMap.computeIfAbsent(currentMxCellId, k -> new ArrayList<>()).add(systemInteractionMsgId);
                }
            }
            
            // 生成SystemInteractTransition:SystemInteractionMessage标签
            // source和target使用SystemInteractObject的xmi:id，不能为空
            for (int idx = 0; idx < messageInfos.size(); idx++) {
                MessageInfo messageInfo = messageInfos.get(idx);
                
                // 获取source和target对应的SystemInteractObject xmi:id
                String sourceSystemInteractId = mxCellToSystemInteractObjectIdMap.get(messageInfo.source);
                String targetSystemInteractId = mxCellToSystemInteractObjectIdMap.get(messageInfo.target);
                
                // 如果直接查找不到，尝试通过父元素查找
                if (sourceSystemInteractId == null || sourceSystemInteractId.isEmpty()) {
                    String parentLifeline = childToParentLifelineMap.get(messageInfo.source);
                    if (parentLifeline != null) {
                        sourceSystemInteractId = mxCellToSystemInteractObjectIdMap.get(parentLifeline);
                    }
                }
                if (targetSystemInteractId == null || targetSystemInteractId.isEmpty()) {
                    String parentLifeline = childToParentLifelineMap.get(messageInfo.target);
                    if (parentLifeline != null) {
                        targetSystemInteractId = mxCellToSystemInteractObjectIdMap.get(parentLifeline);
                    }
                }
                
                // 确保 source 和 target 不为空
                if (sourceSystemInteractId == null) sourceSystemInteractId = "";
                if (targetSystemInteractId == null) targetSystemInteractId = "";
                
                // 获取source和target的生命线类型
                String sourceType = lifelineTypeMap.get(messageInfo.source);
                String targetType = lifelineTypeMap.get(messageInfo.target);
                
                // 确定消息类型
                String messageType = determineMessageType(sourceType, targetType);
                
                // 计算前序消息（前一个消息的xmi:id）
                String preMessage = "";
                if (idx > 0) {
                    MessageInfo prevMsg = messageInfos.get(idx - 1);
                    preMessage = messageToSystemInteractionIdMap.get(prevMsg.id);
                }
                
                // 计算后序消息（后一个消息的xmi:id）
                String postMessage = "";
                if (idx < messageInfos.size() - 1) {
                    MessageInfo nextMsg = messageInfos.get(idx + 1);
                    postMessage = messageToSystemInteractionIdMap.get(nextMsg.id);
                }
                
                stringBuilderP.append("    <SystemInteractTransition:SystemInteractionMessage xmi:id=\"")
                      .append(messageToSystemInteractionIdMap.get(messageInfo.id))
                      .append("\" source=\"")
                      .append(sourceSystemInteractId)
                      .append("\" target=\"")
                      .append(targetSystemInteractId)
                      .append("\" base_Message=\"")
                      .append(messageIdMap.get(messageInfo.id))
                      .append("\" sequence=\"")
                      .append(messageInfo.sequence)
                      .append("\" messageType=\"")
                      .append(messageType)
                      .append("\" preMessage=\"")
                      .append(preMessage)
                      .append("\" postMessage=\"")
                      .append(postMessage)
                      .append("\"/>").append("\n");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return result.toString();
    }
    
    // 内部类用于存储消息信息
    private static class MessageInfo {
        String id;
        String source;
        String target;
        String value;
        int sequence;
    }
    
    // 辅助方法：根据style和value确定生命线类型
    private String determineLifelineType(String style, String value) {
        if (style != null && style.contains("participant=umlActor")) {
            return TYPE_USER;
        }
        if (value != null) {
            if (value.contains("页面")) {
                return TYPE_UI_PAGE;
            } else if (value.contains("中台服务")) {
                return TYPE_MIDDLE_PLATFORM;
            } else if (value.contains("后台服务")) {
                return TYPE_BACKEND;
            } else if (value.contains("实体") || value.contains("数据")) {
                return TYPE_ENTITY;
            }
        }
        // 默认返回实体类型
        return TYPE_ENTITY;
    }
    
    // 辅助方法：根据source和target的类型确定消息类型
    private String determineMessageType(String sourceType, String targetType) {
        if (sourceType == null) sourceType = "";
        if (targetType == null) targetType = "";
        
        // userInteract：用户和UI页面间的消息
        if ((TYPE_USER.equals(sourceType) && TYPE_UI_PAGE.equals(targetType)) ||
            (TYPE_UI_PAGE.equals(sourceType) && TYPE_USER.equals(targetType))) {
            return "userInteract";
        }
        
        // pageJump：UI页面之间的消息
        if (TYPE_UI_PAGE.equals(sourceType) && TYPE_UI_PAGE.equals(targetType)) {
            return "pageJump";
        }
        
        // page2middleRequest：UI页面指向中台的消息
        if (TYPE_UI_PAGE.equals(sourceType) && TYPE_MIDDLE_PLATFORM.equals(targetType)) {
            return "page2middleRequest";
        }
        
        // middle2pageReply：中台指向UI页面的消息
        if (TYPE_MIDDLE_PLATFORM.equals(sourceType) && TYPE_UI_PAGE.equals(targetType)) {
            return "middle2pageReply";
        }
        
        // middle2backendRequest：中台指向后台的消息
        if (TYPE_MIDDLE_PLATFORM.equals(sourceType) && TYPE_BACKEND.equals(targetType)) {
            return "middle2backendRequest";
        }
        
        // backend2middleReply：后台指向中台的消息
        if (TYPE_BACKEND.equals(sourceType) && TYPE_MIDDLE_PLATFORM.equals(targetType)) {
            return "backend2middleReply";
        }
        
        // backend2entityRequest：后台指向实体的消息
        if (TYPE_BACKEND.equals(sourceType) && TYPE_ENTITY.equals(targetType)) {
            return "backend2entityRequest";
        }
        
        // entity2backendReply：实体指向后台的消息
        if (TYPE_ENTITY.equals(sourceType) && TYPE_BACKEND.equals(targetType)) {
            return "entity2backendReply";
        }
        
        // 默认返回空字符串
        return "";
    }
    
}
