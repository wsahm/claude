package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.DataFlowDiagram;
import com.sunsheen.mom.design.pojo.entity.Factory;
import com.sunsheen.mom.design.pojo.entity.FlowDiagramTotal;
import com.sunsheen.mom.design.pojo.entity.Major;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.entity.UmlData;
import com.sunsheen.mom.design.repository.DataFlowDiagramRepository;
import com.sunsheen.mom.design.repository.FactoryRepository;
import com.sunsheen.mom.design.repository.FlowDiagramTotalRepository;
import com.sunsheen.mom.design.repository.MajorRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.UmlDataRepository;
import com.sunsheen.mom.design.service.XmlModelService;
import com.sunsheen.mom.design.uml.FragmentIdExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static cn.hutool.core.text.CharSequenceUtil.removeSuffix;

@Component
public class SjlfxPackage {

    @Autowired
    private FlowDiagramTotalRepository flowDiagramTotalRepository;
    @Autowired
    private DataFlowDiagramRepository dataFlowDiagramRepository;
    @Autowired
    private UmlDataRepository umlDataRepository;
    @Autowired
    private SceneRepository sceneRepository;
    @Autowired
    private FactoryRepository factoryRepository;
    @Autowired
    private MajorRepository majorRepository;
    List<String> opaqueAction_xml_list = new ArrayList<>();



    public String sjlfx(Scene scene){
        opaqueAction_xml_list.clear();
        // 初始化数据流数据
        initDB_DataFlow(scene);
        StringBuilder xmlBuilder = new StringBuilder();
        // 流程分析 【ay】
        // 根据 scene_id 查询flow_diagram_total表里面数据
        String scene_id = scene.getId();
        String scene_name = scene.getName();
        FlowDiagramTotal flowDiagramTotal = flowDiagramTotalRepository.findBySceneId(scene_id);
        if (flowDiagramTotal != null) {
            String content = flowDiagramTotal.getContent();
            // 查找所有type=SwimmingLaneElement的节点
            List<Map<String, Object>> swimmingLaneElementDataList = parseLaneInnerCells(content);


            List<String> edge_xml_list = new ArrayList<>(); // 添加用于存储edge标签的列表
            // 生成node
            String node = "";
            for (int i = 0; i < swimmingLaneElementDataList.size(); i++) {
                Map<String, Object> swimmingLaneElementDataMap = swimmingLaneElementDataList.get(i);
//                        String id = "_ProcNode_" + swimmingLaneElementDataMap.get("id").toString();
                String id = swimmingLaneElementDataMap.get("id").toString();
                if (i == swimmingLaneElementDataList.size() - 1) {
                    node += id;
                } else {
                    node += id + " ";
                }

                // 判断上下节点
                String incoming = ""; // 上节点
                String outgoing = ""; // 下节点
                String edgeId = ""; // 边的ID
                if (i == 0) {
                    // 第一个节点
                    incoming = "_Node_Start";
                    if (swimmingLaneElementDataList.size() > 1) {
                        outgoing = swimmingLaneElementDataList.get(1).get("id").toString();
                        edgeId = "_Edge_Start_To_" + outgoing;
                        // 生成从开始节点到第一个节点的边
                        String edge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + edgeId + "\" " +
                                "source=\"" + incoming + "\" target=\"" + outgoing + "\"/>";
                        edge_xml_list.add(edge_xml);
                    } else {
                        outgoing = "_Node_End";
                        edgeId = "_Edge_Start_To_End";
                        // 生成从开始节点到结束节点的边
                        String edge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + edgeId + "\" " +
                                "source=\"" + incoming + "\" target=\"" + outgoing + "\"/>";
                        edge_xml_list.add(edge_xml);
                    }
                } else if (i == swimmingLaneElementDataList.size() - 1) {
                    // 最后一个节点
                    incoming = swimmingLaneElementDataList.get((i - 1)).get("id").toString();
                    outgoing = "_Node_End";
                    edgeId = "_Edge_" + incoming + "_To_End";
                    // 生成从前一个节点到结束节点的边
                    String edge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + edgeId + "\" " +
                            "source=\"" + incoming + "\" target=\"" + outgoing + "\"/>";
                    edge_xml_list.add(edge_xml);
                    // 生成从前一个节点到当前节点的边（如果不是第一个节点）
                    if (i > 0) {
                        String prevNodeId = swimmingLaneElementDataList.get((i - 1)).get("id").toString();
                        String currentEdgeId = "_Edge_" + prevNodeId + "_To_" + id;
                        String currentEdge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + currentEdgeId + "\" " +
                                "source=\"" + prevNodeId + "\" target=\"" + id + "\"/>";
                        edge_xml_list.add(currentEdge_xml);
                    }
                } else {
                    // 中间节点
                    incoming = swimmingLaneElementDataList.get((i - 1)).get("id").toString();
                    outgoing = swimmingLaneElementDataList.get((i + 1)).get("id").toString();
                    // 生成从前一个节点到当前节点的边
                    String prevEdgeId = "_Edge_" + incoming + "_To_" + id;
                    String prevEdge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + prevEdgeId + "\" " +
                            "source=\"" + incoming + "\" target=\"" + id + "\"/>";
                    edge_xml_list.add(prevEdge_xml);

                    // 生成从当前节点到后一个节点的边
                    String nextEdgeId = "_Edge_" + id + "_To_" + outgoing;
                    String nextEdge_xml = "<edge xmi:type=\"uml:ControlFlow\" xmi:id=\"" + nextEdgeId + "\" " +
                            "source=\"" + id + "\" target=\"" + outgoing + "\"/>";
                    edge_xml_list.add(nextEdge_xml);
                }

                String value = swimmingLaneElementDataMap.get("value").toString();
                String opaqueAction_xml = "<node xmi:type=\"uml:OpaqueAction\" xmi:id=\"" + id + "\" " +
                        "name=\" " + value + " \" incoming=\"" + incoming + "\" outgoing=\"" + outgoing + "\"/>";
                opaqueAction_xml_list.add(opaqueAction_xml);

            }
            //String packagedElement_xml_start = "<packagedElement xmi:type=\"uml:Activity\" xmi:id=\"" + "_ProcFlow_Activity_" + scene.getId()
            //        + "\" name=\"" + scene_name + "\" node=\"" + node + "\" >";
            String packagedElement_xml_start = "<packagedElement xmi:type=\"uml:Activity\" xmi:id=\"" + "_ProcFlow_Activity_" + scene.getId()
                    + "\" name=\"" + scene_name + "\" node=\"" + node + "\" group=\"" + getSwimlaneIds(content) + "\" >";
            String packagedElement_xml_end = "</packagedElement>";


            xmlBuilder.append("      ").append("<!-- 流程分析图-->").append("\n");
            xmlBuilder.append("      ").append(packagedElement_xml_start).append("\n");
            for (String opaqueAction_xml : opaqueAction_xml_list) {
                xmlBuilder.append("        ").append(opaqueAction_xml).append("\n");
            }
            // 添加edge标签的输出
            for (String edge_xml : edge_xml_list) {
                xmlBuilder.append("        ").append(edge_xml).append("\n");
            }
            xmlBuilder.append("      ").append(packagedElement_xml_end).append("\n");
        }
        // 生成数据流Package
        xmlBuilder.append(generateDataFlowPackage(scene.getId()));
        return xmlBuilder.toString();
    }
    // 缓存数据流图信息
    List<DataFlowDiagramInfo> dataFlowDiagramInfos = new ArrayList<>();
    private Map<String, String> controlFlowIdMap = new HashMap<>();
    private String generateDataFlowPackage(String sceneId) {

        if (dataFlowDiagramInfos.isEmpty()) {
            return "";
        }

        StringBuilder packagesBuilder = new StringBuilder();
        packagesBuilder.append("      <!-- 数据流图定义 -->\n");

        for (DataFlowDiagramInfo diagramInfo : dataFlowDiagramInfos) {
            packagesBuilder.append(generateDataFlowPackage(diagramInfo,sceneId));
        }

        return packagesBuilder.toString();
    }

    /**
     * 生成单个数据流图的UML包定义
     * @param diagramInfo 数据流图信息
     * @return 单个数据流包的XML片段
     */
    private String generateDataFlowPackage(DataFlowDiagramInfo diagramInfo, String sceneId) {
        StringBuilder packageBuilder = new StringBuilder();

        // 创建数据流图对应的活动图包
        packageBuilder.append("      <packagedElement xmi:type=\"uml:Activity\" xmi:id=\"").append(diagramInfo.getUmlPackageId()).append("\" name=\"").append(escapeXml(diagramInfo.getName())).append("\">\n");

        // 添加所有节点
        // 1. 处理过程节点
        packageBuilder.append("      <!-- 处理过程节点 -->\n");
        for (XmlNode node : diagramInfo.getOpaqueActions()) {
            //截取掉_DataNode_0
            String umlId = node.getUmlId();
            String result2 = removeDataNodeSuffix(umlId);
            packageBuilder.append("        <node xmi:type=\"uml:OpaqueAction\" xmi:id=\"").append(result2).append("\" name=\"").append(escapeXml(node.getName())).append("\"/>\n");
        }

        // 2. 数据存储节点
        packageBuilder.append("      <!-- 数据存储节点 -->\n");
        for (XmlNode node : diagramInfo.getDataStoreNodes()) {
            //截取掉_DataNode_0
            String umlId = node.getUmlId();
            String result2 = removeDataNodeSuffix(umlId);
            packageBuilder.append("        <node xmi:type=\"uml:DataStoreNode\" xmi:id=\"").append(result2).append("\" name=\"").append(escapeXml(node.getName())).append("\"/>\n");
        }

        // 3. 数据源节点
        packageBuilder.append("      <!-- 数据源节点 -->\n");
        for (XmlNode node : diagramInfo.getInputPins()) {
            //截取掉_DataNode_0
            String umlId = node.getUmlId();
            String result2 = removeSuffix(umlId, "tQIQJ_");
            packageBuilder.append("        <node xmi:type=\"uml:DataStoreNode\" xmi:id=\"").append(result2).append("\" name=\"").append(escapeXml(node.getName())).append("\"/>\n");
        }

        packageBuilder.append("      <!-- 数据流节点 -->\n");
        // 添加所有流
        // 1. 数据流
        for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getObjectFlows()) {
            if (flow.getSourceUmlId() == null || flow.getTargetUmlId() == null) {
                continue; // 跳过无效的流
            }
            //截取掉_DataNode_0
            String umlId = flow.getUmlId();
            String result2 = removeDataNodeSuffixV2(umlId);

            String sourceUmlId = flow.getSourceUmlId();
            String s = removeDataNodeSuffix(sourceUmlId);

            String targetUmlId = flow.getTargetUmlId();
            String s1 = removeDataNodeSuffix(targetUmlId);
            packageBuilder.append("        <edge xmi:type=\"uml:ObjectFlow\" xmi:id=\"").append(result2).append("\" source=\"").append(s).append("\" target=\"").append(s1).append("\"/>\n");
        }
        // 2. 控制流
        DataFlowDiagram bySceneId = dataFlowDiagramRepository.findBySceneId(sceneId);
        String dfd1DrawioContent = bySceneId.getDfd1DrawioContent();
        List<DataFlowEdge> dataFlowEdges = parseDataFlowEdges(dfd1DrawioContent);
        packageBuilder.append("      <!-- 控制流节点 -->\n");
        if (!dataFlowEdges.isEmpty()){
            for (DataFlowEdge dataFlowEdge : dataFlowEdges) {
                // 添加空值检查和长度检查
                String id = dataFlowEdge.getId();
                String source = dataFlowEdge.getSource();
                String target = dataFlowEdge.getTarget();

                // 确保字符串不为空且长度大于1才执行 substring(1)
                String edgeId = (id != null && id.length() > 1) ? id.substring(1) : id;
                String edgeSource = (source != null && source.length() > 1) ? source.substring(1) : source;
                String edgeTarget = (target != null && target.length() > 1) ? target.substring(1) : target;

                packageBuilder.append("        <edge xmi:type=\"uml:ControlFlow\" xmi:id=\"")
                        .append(edgeId)
                        .append("\" source=\"")
                        .append(edgeSource.replaceAll("-(\\d+)$", "_$1"))
                        .append("\" target=\"")
                        .append(edgeTarget.replaceAll("-(\\d+)$", "_$1"))
                        .append("\"/>\n");
            }
        }

        // 2. 控制流
//        for (XmlFlow flow : diagramInfo.getControlFlows()) {
//            if (flow.getSourceUmlId() == null || flow.getTargetUmlId() == null) {
//                continue; // 跳过无效的流
//            }
//
//            packageBuilder.append("        <edge xmi:type=\"uml:ControlFlow\" xmi:id=\"").append(flow.getUmlId()).append("\" source=\"").append(flow.getSourceUmlId()).append("\" target=\"").append(flow.getTargetUmlId()).append("\"/>\n");
//        }

        packageBuilder.append("      </packagedElement>\n");

        return packageBuilder.toString();
    }
    private String removeDataNodeSuffix(String umlId) {
        if (umlId == null || umlId.isEmpty()) {
            return umlId;
        }

        // 使用正则表达式移除"_DataNode_"及其后面的数字部分
        return umlId.replaceAll("_DataNode_\\d+", "");
    }
    /**
     * 数据流图连线数据结构
     */
    private static class DataFlowEdge {
        private String id;
        private String source;
        private String target;
        private String style;
        private boolean relative;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }

        public String getTarget() { return target; }
        public void setTarget(String target) { this.target = target; }

        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }

        public boolean isRelative() { return relative; }
        public void setRelative(boolean relative) { this.relative = relative; }

        @Override
        public String toString() {
            return "DataFlowEdge{" +
                    "id='" + id + '\'' +
                    ", source='" + source + '\'' +
                    ", target='" + target + '\'' +
                    ", style='" + style + '\'' +
                    ", relative=" + relative +
                    '}';
        }
    }

    /**
     * 解析数据流图XML中的连线结构
     *
     * @param diagramContent 数据流图XML内容
     * @return 连线信息列表
     */
    private List<DataFlowEdge> parseDataFlowEdges(String diagramContent) {
        List<DataFlowEdge> edges = new ArrayList<>();
        controlFlowIdMap.clear(); // 清空旧数据

        if (diagramContent == null || diagramContent.isEmpty()) {
            return edges;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document = builder.parse(new InputSource(new StringReader(diagramContent)));
            document.getDocumentElement().normalize();

            XPath xpath = XPathFactory.newInstance().newXPath();
            NodeList edgeNodeList = (NodeList) xpath.evaluate(
                    "//mxCell[@edge='1']",
                    document,
                    XPathConstants.NODESET
            );

            // 定义需要解析的特定连接关系
            Set<String> targetEdges = new HashSet<>();
            targetEdges.add("7tQIQJ_ElmOSyg8Bs4uM-4->7tQIQJ_ElmOSyg8Bs4uM-7"); // AO执行过程信息监控 -> AO执行过程调度
            targetEdges.add("7tQIQJ_ElmOSyg8Bs4uM-7->7tQIQJ_ElmOSyg8Bs4uM-12"); // AO执行过程调度 -> 在制品冻结
            targetEdges.add("7tQIQJ_ElmOSyg8Bs4uM-12->7tQIQJ_ElmOSyg8Bs4uM-21"); // 在制品冻结 -> 在制品接收
            targetEdges.add("7tQIQJ_ElmOSyg8Bs4uM-21->7tQIQJ_ElmOSyg8Bs4uM-21"); // 在制品接收 -> 最后节点（需要特殊处理）

            for (int i = 0; i < edgeNodeList.getLength(); i++) {
                Element element = (Element) edgeNodeList.item(i);
                
                String sourceId = element.getAttribute("source");
                String targetId = element.getAttribute("target");
                
                // 检查是否是我们需要的特定连接线
                String edgeKey = sourceId + "->" + targetId;
                // 特殊处理最后一个节点的情况
                if (targetId == null || targetId.isEmpty()) {
                    // 查找目标点为null但有目标点坐标的连接线
                    NodeList targetPoints = element.getElementsByTagName("mxPoint");
                    for (int j = 0; j < targetPoints.getLength(); j++) {
                        Element point = (Element) targetPoints.item(j);
                        if (point.hasAttribute("as") && "targetPoint".equals(point.getAttribute("as"))) {
                            edgeKey = sourceId + "->" + sourceId; // 特殊标识
                            break;
                        }
                    }
                }
                
                if (!targetEdges.contains(edgeKey)) {
                    continue; // 跳过不需要的连接线
                }

                DataFlowEdge edge = new DataFlowEdge();

                edge.setId(element.getAttribute("id"));
                edge.setSource(sourceId);
                edge.setTarget(targetId);
                edge.setStyle(element.getAttribute("style"));

                parseEdgeGeometry(element, edge);

                edges.add(edge);

                // 构造 edgeId 并建立映射
                String edgeId = edge.getId().length() > 1 ? edge.getId().substring(1) : edge.getId();
                controlFlowIdMap.put(edge.getId(), edgeId); // 原始ID -> edgeId 映射
            }

        } catch (ParserConfigurationException | SAXException | IOException | javax.xml.xpath.XPathExpressionException e) {
            System.out.println("解析数据流图连线时出错: " + e.getMessage());
            e.printStackTrace();
        }

        return edges;
    }
    /**
     * 解析连线的几何信息
     */
    private void parseEdgeGeometry(Element edgeElement,DataFlowEdge edge) {
        try {
            NodeList geometryNodes = edgeElement.getElementsByTagName("mxGeometry");
            if (geometryNodes.getLength() > 0) {
                Element geometryElement = (Element) geometryNodes.item(0);
                // 可以进一步解析相对位置等信息
                String relative = geometryElement.getAttribute("relative");
                edge.setRelative("1".equals(relative));
            }
        } catch (Exception e) {
            // 忽略几何信息解析错误
        }
    }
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
    private String getSwimlaneIds(String content) {
        StringBuilder swimlaneIds = new StringBuilder();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));

            XPath xpath = XPathFactory.newInstance().newXPath();
            // 查找所有类型为Swimlane的元素
            NodeList swimlaneNodes = (NodeList) xpath.evaluate(
                    "//mxCell[@type='swimlane']", document, XPathConstants.NODESET);

            for (int i = 0; i < swimlaneNodes.getLength(); i++) {
                Element element = (Element) swimlaneNodes.item(i);
                String id = element.getAttribute("id");
                if (id != null && !id.isEmpty()) {
                    if (swimlaneIds.length() > 0) {
                        swimlaneIds.append(" ");
                    }
                    swimlaneIds.append(id);
                }
            }
        } catch (Exception e) {
            System.out.println("解析泳道信息失败: " + e.getMessage());
        }

        return swimlaneIds.toString();
    }

    private String removeDataNodeSuffixV2(String umlId) {
        if (umlId == null || umlId.isEmpty()) {
            return umlId;
        }

        // 使用正则表达式移除"_DataFlow_"及其后面的数字部分
        return umlId.replaceAll("_DataFlow_\\d+", "");
    }

    private static class DataFlowDiagramInfo {
        String id;
        String name;
        String umlPackageId; // 数据流图对应的UML包ID
        String proId;       // profile对应的ID
        List<XmlNode> opaqueActions = new ArrayList<>();// 处理过程节点
        List<XmlNode> dataStoreNodes = new ArrayList<>();// 数据存储节点
        List<XmlNode> inputPins = new ArrayList<>();   // 数据源节点
        List<XmlFlow> objectFlows = new ArrayList<>();  // 数据流
        List<XmlFlow> controlFlows = new ArrayList<>();  // 控制流

        public DataFlowDiagramInfo(String id, String name) {
            this.id = id;
            this.name = name;
            this.umlPackageId = "_DataFlowPackage_" + id.replaceAll("[^a-zA-Z0-9]", "_");
            this.proId = "Pro_" + umlPackageId;
        }

        private static class XmlFlow {
            String id;
            String source;
            String target;
            String type; // 数据流/控制流
            String name; // 流名称
            String umlId; // 预生成的UML ID
            String proId;   // profile对应的ID
            String sourceUmlId; // 源节点UML ID
            String targetUmlId; // 目标节点UML ID
            String dataId;      // 数据流专属：按规则赋值的dataId
            String sourceProId; // 源节点proId（从节点获取，避免拼接错误）
            String targetProId; // 目标节点proId（从节点获取，避免拼接错误）

            public XmlFlow(String id, String source, String target, String type) {
                this.id = id;
                this.source = source;
                this.target = target;
                this.type = type;
                this.name = "";
                this.umlId = generateUmlId(type, id);
                // 初始化默认值，避免空指针
                this.sourceProId = "";
                this.targetProId = "";
                this.dataId = "";
            }

            // 生成UML ID和proId（原有逻辑优化：确保唯一性）
            private String generateUmlId(String type, String id) {
                String prefix = type.equals("objectFlow") ? "_DataFlow_" : "_ControlFlow_";
                // 替换特殊字符，确保ID符合XML规范
                String generateId = prefix + id.replaceAll("[^a-zA-Z0-9]", "_");
                this.proId = "Pro_" + generateId;  // proId统一格式：Pro_+UML ID
                return generateId;
            }

            // Getter和Setter方法（优化：补充必要的Setter，修正ProId获取逻辑）
            public String getId() { return id; }
            public String getSource() { return source; }
            public String getTarget() { return target; }
            public String getType() { return type; }
            public String getName() { return name; }
            public void setName(String name) { this.name = name; }
            public String getUmlId() { return umlId; }
            public String getProId() { return proId; } // 直接返回预生成的proId，避免重复拼接

            // 源节点UML ID相关
            public String getSourceUmlId() { return sourceUmlId; }
            public void setSourceUmlId(String sourceUmlId) { this.sourceUmlId = sourceUmlId; }

            // 目标节点UML ID相关
            public String getTargetUmlId() { return targetUmlId; }
            public void setTargetUmlId(String targetUmlId) { this.targetUmlId = targetUmlId; }

            // 源节点ProId相关（新增Setter，由calculateDataFlowProperties方法赋值）
            public String getSourceProId() { return sourceProId; }
            public void setSourceProId(String sourceProId) { this.sourceProId = sourceProId; }

            // 目标节点ProId相关（新增Setter，由calculateDataFlowProperties方法赋值）
            public String getTargetProId() { return targetProId; }
            public void setTargetProId(String targetProId) { this.targetProId = targetProId; }

            // DataId相关（新增Setter，由calculateDataFlowProperties方法赋值）
            public String getDataId() { return dataId; }
            public void setDataId(String dataId) { this.dataId = dataId; }
        }

        // Getter方法
        public String getId() { return id; }
        public String getName() { return name; }
        public String getUmlPackageId() { return umlPackageId; }
        public String getProId() { return proId; }
        public List<XmlNode> getOpaqueActions() { return opaqueActions; }
        public List<XmlNode> getDataStoreNodes() { return dataStoreNodes; }
        public List<XmlNode> getInputPins() { return inputPins; }
        public List<XmlFlow> getObjectFlows() { return objectFlows; }
        public List<XmlFlow> getControlFlows() { return controlFlows; }
    }

    private static class XmlNode {
        String id;
        String name;
        String type; // 新增类型字段：处理过程/数据存储/数据源
        String umlId; // 预生成的UML ID
        String proId;   // profile对应的ID
        String description; // 节点描述信息
        private List<String> incomings;  // 输入节点proId列表
        private List<String> outgoings;  // 输出节点proId列表

        public XmlNode(String id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.umlId = generateUmlId(type, id);
            this.description = "";
            this.incomings = new ArrayList<>();
            this.outgoings = new ArrayList<>();
        }

        private String generateUmlId(String type, String id) {
            String prefix = switch (type) {
                case "opaqueAction" -> "_DataProcess_";
                case "dataStore" -> "_DataStore_";
                case "inputPin" -> "_DataSource_";
                default -> "_DataNode_";
            };
            String generateId = prefix + id.replaceAll("[^a-zA-Z0-9]", "_");
            this.proId = "Pro_" + generateId;
            return generateId;
        }

        // Getter方法
        public String getId() { return id; }
        public String getName() { return name; }
        public String getType() { return type; }
        public String getUmlId() { return umlId; }
        public String getProId() { return proId; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public List<String> getIncomings() {return incomings; }
        public void setIncomings(List<String> incomings) {this.incomings = incomings;}
        public List<String> getOutgoings() {return outgoings;}
        public void setOutgoings(List<String> outgoings) {this.outgoings = outgoings;}
    }

    // 通用的节点输入输出计算方法
    // incomings 存储流入该节点的流的 xmi:id（流的 proId 经过转换）
    // outgoings 存储从该节点流出的流的 xmi:id（流的 proId 经过转换）
    private void calculateNodeInOut(DataFlowDiagramInfo diagramInfo, XmlNode node) {
        List<String> incomingFlowIds = new ArrayList<>();
        List<String> outgoingFlowIds = new ArrayList<>();

        // 检查所有数据流
        for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getObjectFlows()) {
            // 流入当前节点的流：流的目标节点是当前节点
            if (flow.getTargetUmlId() != null && flow.getTargetUmlId().equals(node.getUmlId())) {
                // 存储流的 xmi:id（经过转换的 proId）
                String flowXmiId = removeDataNodePrefix2(flow.getProId());
                if (flowXmiId != null && !flowXmiId.isEmpty()) {
                    incomingFlowIds.add(flowXmiId);
                }
            }
            // 从当前节点流出的流：流的源节点是当前节点
            if (flow.getSourceUmlId() != null && flow.getSourceUmlId().equals(node.getUmlId())) {
                // 存储流的 xmi:id（经过转换的 proId）
                String flowXmiId = removeDataNodePrefix2(flow.getProId());
                if (flowXmiId != null && !flowXmiId.isEmpty()) {
                    outgoingFlowIds.add(flowXmiId);
                }
            }
        }

        // 检查所有控制流（处理过程节点可能有控制流）
        for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getControlFlows()) {
            // 流入当前节点的控制流
            if (flow.getTargetUmlId() != null && flow.getTargetUmlId().equals(node.getUmlId())) {
                // 存储控制流的 xmi:id（控制流使用原始 proId）
                String flowXmiId = flow.getProId();
                if (flowXmiId != null && !flowXmiId.isEmpty()) {
                    incomingFlowIds.add(flowXmiId);
                }
            }
            // 从当前节点流出的控制流
            if (flow.getSourceUmlId() != null && flow.getSourceUmlId().equals(node.getUmlId())) {
                // 存储控制流的 xmi:id（控制流使用原始 proId）
                String flowXmiId = flow.getProId();
                if (flowXmiId != null && !flowXmiId.isEmpty()) {
                    outgoingFlowIds.add(flowXmiId);
                }
            }
        }

        node.setIncomings(incomingFlowIds);
        node.setOutgoings(outgoingFlowIds);
    }

    // 根据节点UML ID查找对应的proId
    private String getNodeProIdByUmlId(  DataFlowDiagramInfo diagramInfo, String umlId) {
        // 检查处理过程节点
        for (  XmlNode node : diagramInfo.getOpaqueActions()) {
            if (node.getUmlId().equals(umlId)) {
                return node.getProId();
            }
        }
        // 检查数据存储节点
        for (  XmlNode node : diagramInfo.getDataStoreNodes()) {
            if (node.getUmlId().equals(umlId)) {
                return node.getProId();
            }
        }
        // 检查数据源节点
        for (  XmlNode node : diagramInfo.getInputPins()) {
            if (node.getUmlId().equals(umlId)) {
                return node.getProId();
            }
        }
        return null;
    }

    // 计算数据流的关键属性（dataId、sourceProId、targetProId）
    private void calculateDataFlowProperties(DataFlowDiagramInfo diagramInfo) {
        // 1. 先构建「节点UML ID → 节点对象」的映射，加速查询
        Map<String, XmlNode> umlIdToNodeMap = new HashMap<>();
        // 数据存储节点
        diagramInfo.getDataStoreNodes().forEach(node -> umlIdToNodeMap.put(node.getUmlId(), node));
        // 处理过程节点
        diagramInfo.getOpaqueActions().forEach(node -> umlIdToNodeMap.put(node.getUmlId(), node));
        // 数据源节点
        diagramInfo.getInputPins().forEach(node -> umlIdToNodeMap.put(node.getUmlId(), node));

        // 2. 遍历所有数据流，计算属性
        for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getObjectFlows()) {
            // 2.1 补全sourceProId：基于源节点UML ID获取对应节点的proId
            XmlNode sourceNode = umlIdToNodeMap.get(flow.getSourceUmlId());
            if (sourceNode != null) {
                // 对于DataStore类型节点，需要转换为与DataStore标签xmi:id一致的格式
                String sourceProId = convertProIdForProfile(sourceNode);
                flow.setSourceProId(sourceProId);
            } else {
                System.out.println("警告：找不到源节点 " + flow.getSourceUmlId() + " 对应的proId");
            }

            // 2.2 补全targetProId：基于目标节点UML ID获取对应节点的proId
            XmlNode targetNode = umlIdToNodeMap.get(flow.getTargetUmlId());
            if (targetNode != null) {
                // 对于DataStore类型节点，需要转换为与DataStore标签xmi:id一致的格式
                String targetProId = convertProIdForProfile(targetNode);
                flow.setTargetProId(targetProId);
            } else {
                System.out.println("警告：找不到目标节点 " + flow.getTargetUmlId() + " 对应的proId");
            }

            // 2.3 计算dataId：按规则「输入节点含DataStore则取输入proId，否则取输出proId」
            String dataId = "";
            // 判断输入节点是否为数据存储节点
            if (sourceNode != null && "datastore".equals(sourceNode.getType())) {
                dataId = sourceNode.getProId();
            }
            // 输入节点非数据存储，取输出节点proId
            else if (targetNode != null) {
                dataId = targetNode.getProId();
            }
            // 设置计算后的dataId
            flow.setDataId(dataId);
        }
    }
    
    /**
     * 根据节点类型转换proId为Profile标签中使用的xmi:id格式
     * DataStore节点：转换为 "DataStore" + proId.substring(15) 格式
     * 其他节点：使用原始proId
     */
    private String convertProIdForProfile(XmlNode node) {
        String proId = node.getProId();
        if ("datastore".equals(node.getType())) {
            // DataStore节点的xmi:id格式为 "DataStore" + proId.substring(15)
            if (proId != null && proId.length() > 15) {
                return "DataStore" + proId.substring(15);
            } else {
                return "DataStore" + proId;
            }
        }
        // 其他类型节点使用原始proId
        return proId;
    }

    // 需求UML存储缓存
    private Map<String, String> tagIdCache = new HashMap<>();

    
    public String getIdByTagNameAndName(String tagName, String name) {
        String key = tagName + ":" + name;
        return tagIdCache.get(key);
    }


    /**
     * 查找匹配的流XMI ID
     * @param dataValue 包含一个或多个dataId的字符串，用空格分隔
     * @param objectFlows 对象流列表
     * @return 匹配的proId，用空格分隔
     */
    private String findMatchingFlowXmiId(String dataValue, List<DataFlowDiagramInfo.XmlFlow> objectFlows) {
        if (dataValue == null || dataValue.isEmpty() || objectFlows == null || objectFlows.isEmpty()) {
            return dataValue;
        }

        // 按空格分割输入值
        String[] dataIds = dataValue.trim().split("\\s+");
        List<String> matchedProIds = new ArrayList<>();

        // 遍历所有数据ID
        for (String dataId : dataIds) {
            // 查找匹配的流
            for (DataFlowDiagramInfo.XmlFlow flow : objectFlows) {
                if (dataId.equals(flow.getDataId())) {
                    matchedProIds.add(flow.getProId());
                    break; // 找到匹配项后跳出内层循环
                }
            }
        }

        // 如果没有找到任何匹配项，返回原始值
        if (matchedProIds.isEmpty()) {
            return dataValue;
        }

        // 将匹配的proId用空格连接起来返回
        return String.join(" ", matchedProIds);
    }

    // 创建一个辅助方法来移除所有出现的"Pro__DataNode_0"
    private String removeDataNodePrefix(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        // 使用String.replace方法移除所有出现的"Pro__DataNode_0"
        return str.replace("Pro__DataNode_0", "");
    }

    private String removeDataNodePrefix2(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        // 使用String.replace方法移除所有出现的"Pro__DataFlow_0"
        return str.replace("Pro__DataFlow_0", "");
    }

    String dataStorexmiid = "";
    public String generateDataFlowProfileDefinition(String sceneId) {

        // 先处理所有节点的incomings和outgoings计算
        for (DataFlowDiagramInfo diagramInfo : dataFlowDiagramInfos) {
            // 1. 处理数据存储节点
            for (XmlNode dataStore : diagramInfo.getDataStoreNodes()) {
                calculateNodeInOut(diagramInfo, dataStore);
            }

            // 2. 处理过程节点
            for (XmlNode process : diagramInfo.getOpaqueActions()) {
                calculateNodeInOut(diagramInfo, process);
            }

            calculateDataFlowProperties(diagramInfo);
        }

        StringBuilder xmlBuilder = new StringBuilder();

        xmlBuilder.append("  <!-- 数据流Profile定义 -->\n");

        for (DataFlowDiagramInfo diagramInfo : dataFlowDiagramInfos) {
            xmlBuilder.append("  <!-- 数据源 Profile -->\n");
            for (XmlNode node : diagramInfo.getInputPins()) {
                xmlBuilder.append("  <DataflowOneNode:DataSource xmi:id=\"").append(node.getProId()).append("\" ");
                // 如果不存在业务对象的id值，则不生成relatedObject属性
                String relatedObjectId = getIdByTagNameAndName("BusinessObjectNode:BusinessObject",node.getName());
                if (relatedObjectId != null) {
                    xmlBuilder.append("relatedObject=\"").append(relatedObjectId).append("\" ");
                }
                // 如果不存在角色的id值，则不生成relatedRole属性
                //String relatedRoleId = getIdByTagNameAndName("BusinessRoleNode:BusinessRole",node.getName());
                Map<String, String> systemUserCache = XmlServiceImpl.systemUserCache;
                String s = systemUserCache.get(node.getName());
                if (s != null) {
                    xmlBuilder.append("relatedRole=\"").append(s).append("\" ");
                }

                xmlBuilder.append("base_DataStoreNode=\"").append(node.getUmlId()).append("\"/>\n");
            }

            xmlBuilder.append("  <!-- 数据存储 Profile -->\n");
            for (XmlNode node : diagramInfo.getDataStoreNodes()) {
                xmlBuilder.append("  <DataflowOneNode:DataStore xmi:id=\"");
                String proId = node.getProId();
                if (proId != null && proId.length() > 15) {
                    xmlBuilder.append("DataStore"+proId.substring(15));
                    dataStorexmiid = dataStorexmiid + "DataStore"+proId.substring(15) + " ";
                } else {
                    xmlBuilder.append(proId); // 或者使用默认值
                    dataStorexmiid = dataStorexmiid + "DataStore"+proId + " ";
                }
                xmlBuilder.append("\" ");

                // 添加relatedEntity属性，值为对应实体Entity:Entity标签的xmi:id
                Map<String, String> entityCache = GenerateConceptEntityPackage.entityCache;
                String s = entityCache.get(node.getName());
                if (s != null) {
                    xmlBuilder.append("relatedEntity=\"").append(s).append("\" ");
                }

                String incomingsStr = node.getIncomings().stream().collect(Collectors.joining(" "));
                // incomings 已经是流的 xmi:id，直接使用
                xmlBuilder.append("incomings=\"").append(incomingsStr).append("\" ");

                // outgoings 已经是流的 xmi:id，直接使用
                String outgoingsStr = node.getOutgoings().stream().collect(Collectors.joining(" "));
                xmlBuilder.append("outgoings=\"").append(outgoingsStr).append("\" ");

                String umlId = node.getUmlId();
                xmlBuilder.append("base_DataStoreNode=\"");
                if (umlId != null && umlId.length() > 11) {
                    xmlBuilder.append(removeDataNodeSuffix(umlId));
                } else {
                    xmlBuilder.append(removeDataNodeSuffix(umlId));
                }
                xmlBuilder.append("\"");

                // 如果没有子元素，添加自闭合标签，否则添加完整标签
                if (node.getDescription() != null && !node.getDescription().isEmpty()) {
                    xmlBuilder.append(">\n")
                            .append("    <description>").append(escapeXml(node.getDescription())).append("</description>\n")
                            .append("  </DataflowOneNode:DataStore>\n");
                } else {
                    xmlBuilder.append("/>\n");
                }
            }


            xmlBuilder.append("  <!-- 处理过程 Profile -->\n");
            for (XmlNode node : diagramInfo.getOpaqueActions()) {
                xmlBuilder.append("  <DataflowOneNode:Procedure xmi:id=\"").append(removeDataNodePrefix(node.getProId())).append("\" ");
                
                // incomings 已经是流的 xmi:id，直接使用
                String incomingsStr = node.getIncomings().stream().collect(Collectors.joining(" "));
                xmlBuilder.append("incomings=\"").append(incomingsStr).append("\" ");

                // outgoings 已经是流的 xmi:id，直接使用
                String outgoingsStr = node.getOutgoings().stream().collect(Collectors.joining(" "));
                xmlBuilder.append("outgoings=\"").append(outgoingsStr).append("\" ");

                //xmlBuilder.append("base_OpaqueAction=\"").append(node.getUmlId().substring(11)).append("\"");
                String umlId = node.getUmlId();
                //需要去掉umlId的_DataNode_7
                String result = removeDataNodeSuffix(umlId);
                xmlBuilder.append("base_OpaqueAction=\"").append(result).append("\"");

                // 如果没有子元素，添加自闭合标签，否则添加完整标签
                if (node.getDescription() != null && !node.getDescription().isEmpty()) {
                    xmlBuilder.append(">\n")
                            .append("    <description>").append(escapeXml(node.getDescription())).append("</description>\n")
                            .append("  </DataflowOneNode:Procedure>\n");
                } else {
                    xmlBuilder.append("/>\n");
                }
            }


            xmlBuilder.append("  <!-- 数据流 Profile -->\n");
            for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getObjectFlows()) {
                // 避免空指针：补全默认值
                String srcProId = flow.getSourceProId() != null ? flow.getSourceProId() : "";
                String dstProId = flow.getTargetProId() != null ? flow.getTargetProId() : "";
                String dataId = flow.getDataId() != null ? flow.getDataId() : "";

                // 确保src和dst都不为空
                if (srcProId.isEmpty() || dstProId.isEmpty()) {
                    System.out.println("警告：数据流 " + flow.getId() + " 的源或目标节点proId为空，跳过生成");
                    continue; // 跳过src或dst为空的数据流
                }

                xmlBuilder.append("  <DataflowOneFlow:LevelOneDataflow xmi:id=\"").append(removeDataNodePrefix2(flow.getProId())).append("\" ");

                // 安全截取srcProId
                String escapedSrcProId = escapeXml(srcProId);
                String finalSrcProId = escapedSrcProId;
//                if (escapedSrcProId.length() >= 15) {
//                    finalSrcProId = escapedSrcProId.substring(15);
//                }
                //去掉finalSrcProId的
                xmlBuilder.append("src=\"").append(finalSrcProId).append("\" ");

                // 安全截取dstProId
                String escapedDstProId = escapeXml(dstProId);
                String finalDstProId = escapedDstProId;
//                if (escapedDstProId.length() >= 15) {
//                    finalDstProId = escapedDstProId.substring(15);
//                }
                xmlBuilder.append("dst=\"").append(finalDstProId).append("\" ");

                // 安全截取dataId
                String escapedDataId = escapeXml(dataId);
                if (escapedDataId.length() >= 15) {
                    xmlBuilder.append("data=\"").append(escapedDataId.substring(15)).append("\" ");
                } else {
                    xmlBuilder.append("data=\"").append(escapedDataId).append("\" ");
                }

                // 安全截取UmlId
                String umlId = flow.getUmlId();
                if (umlId.length() >= 11) {
                    xmlBuilder.append("base_ObjectFlow=\"").append(umlId.substring(11)).append("\"/>\n");
                } else {
                    xmlBuilder.append("base_ObjectFlow=\"").append(umlId).append("\"/>\n");
                }
            }



            xmlBuilder.append("  <!-- 控制流 Profile -->\n");
            for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getControlFlows()) {
                String sourceUmlId = flow.getSourceUmlId() != null ? flow.getSourceUmlId() : "";
                String targetUmlId = flow.getTargetUmlId() != null ? flow.getTargetUmlId() : "";

                String srcProId = getNodeProIdByUmlId(diagramInfo, sourceUmlId);
                String dstProId = getNodeProIdByUmlId(diagramInfo, targetUmlId);

                srcProId = srcProId != null ? srcProId : "";
                dstProId = dstProId != null ? dstProId : "";

                xmlBuilder.append("  <DataflowOneFlow:LevelOneControlFlow xmi:id=\"").append(flow.getProId()).append("\" ");
                xmlBuilder.append("src=\"").append(escapeXml(srcProId)).append("\" ");
                xmlBuilder.append("dst=\"").append(escapeXml(dstProId)).append("\" ");

                // 使用映射获取正确的 edgeId 作为 base_ControlFlow 的值
                String baseControlFlowId = controlFlowIdMap.getOrDefault(flow.getId(), flow.getUmlId());
//                if (baseControlFlowId.length() > 11) {
//                    baseControlFlowId = baseControlFlowId.substring(11);
//                }
                xmlBuilder.append("base_ControlFlow=\"").append(baseControlFlowId).append("\"/>\n");
            }


            // 收集所有节点的xmi:id（与生成标签时的格式一致）
            List<String> nodeXmiIds = new ArrayList<>();
            
            // 添加数据源节点（DataSource）的xmi:id：node.getProId()
            for (XmlNode node : diagramInfo.getInputPins()) {
                nodeXmiIds.add(node.getProId());
            }
            
            // 添加数据存储节点（DataStore）的xmi:id："DataStore" + proId.substring(15)
            for (XmlNode node : diagramInfo.getDataStoreNodes()) {
                String proId = node.getProId();
                if (proId != null && proId.length() > 15) {
                    nodeXmiIds.add("DataStore" + proId.substring(15));
                } else {
                    nodeXmiIds.add("DataStore" + proId);
                }
            }
            
            // 添加处理过程节点（Procedure）的xmi:id：removeDataNodePrefix(node.getProId())
            for (XmlNode node : diagramInfo.getOpaqueActions()) {
                nodeXmiIds.add(removeDataNodePrefix(node.getProId()));
            }
            
            // 收集所有流的xmi:id（与生成标签时的格式一致）
            List<String> flowXmiIds = new ArrayList<>();
            
            // 添加数据流（LevelOneDataflow）的xmi:id
            for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getObjectFlows()) {
                String srcProId = flow.getSourceProId() != null ? flow.getSourceProId() : "";
                String dstProId = flow.getTargetProId() != null ? flow.getTargetProId() : "";
                if (srcProId.isEmpty() || dstProId.isEmpty()) {
                    continue;
                }
                flowXmiIds.add(removeDataNodePrefix2(flow.getProId()));
            }
            
            // 添加控制流（LevelOneControlFlow）的xmi:id
            for (DataFlowDiagramInfo.XmlFlow flow : diagramInfo.getControlFlows()) {
                flowXmiIds.add(flow.getProId());
            }
            
            UmlData umlData1 = null;
            String s2 = null;
            // 通过sceneId获取Scene，再通过scene -> factory -> major 获取projectId
            Optional<Scene> sceneOpt = sceneRepository.findById(sceneId);
            if (sceneOpt.isPresent()) {
                Scene scene = sceneOpt.get();
                String factoryId = scene.getFactoryId();
                if (factoryId != null) {
                    Optional<Factory> factoryOpt = factoryRepository.findById(factoryId);
                    if (factoryOpt.isPresent()) {
                        String majorId = factoryOpt.get().getMajorId();
                        if (majorId != null) {
                            Optional<Major> majorOpt = majorRepository.findById(majorId);
                            if (majorOpt.isPresent()) {
                                String projectId = majorOpt.get().getProjectId();
                                umlData1 = umlDataRepository.findFirstByProjectId(projectId);
                            }
                        }
                    }
                }
            }
            
            if (umlData1 != null){
                String content = umlData1.getContent();
                String s = FragmentIdExtractor.extractBusinessScenarioNodeId(content);
                // 根据场景名称获取对应的BusinessDataflowDiagram:DataflowNode的xmi:id
                System.out.println("Debug: Calling extractBusinessDataflowDiagramDataflowNodeId with scenarioName=" + diagramInfo.getName());
                System.out.println("Debug: scenarioName bytes=" + java.util.Arrays.toString(diagramInfo.getName().getBytes()));
                s2 = FragmentIdExtractor.extractBusinessDataflowDiagramDataflowNodeId(content, diagramInfo.getName());
                System.out.println("Debug: Result from extractBusinessDataflowDiagramDataflowNodeId=" + s2);
            }else {
                s2 = null;
            }

            // 生成DataflowOneDiagram标签
            xmlBuilder.append("  <DataflowOneNode:DataflowOneDiagram xmi:id=\"").append(diagramInfo.getProId()).append("\" ")
                    .append("nodes=\"").append(String.join(" ", nodeXmiIds)).append("\" ")
                    .append("flows=\"").append(String.join(" ", flowXmiIds)).append("\" ")
                    .append("refinedDfd0Node=\"").append(s2).append("\" ")
                    .append("base_Activity=\"").append(diagramInfo.getUmlPackageId()).append("\"/>\n");

        }

        return xmlBuilder.toString();
    }
    // 清理XML内容的方法
    private String cleanXmlContent(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }

        // 移除XML声明前的所有内容
        int xmlStartIndex = content.indexOf("<?xml");
        if (xmlStartIndex > 0) {
            content = content.substring(xmlStartIndex);
        }

        // 移除UTF-8 BOM头（如果存在）
        if (content.startsWith("\ufeff")) {
            content = content.substring(1);
        }

        // 修剪前后空白
        return content.trim();
    }
    // 初始化数据流数据
    private void initDB_DataFlow(Scene scene) {
        try {
            dataFlowDiagramInfos.clear();
            // 获取图形化的xml数据
            String sceneId = scene.getId();
            DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(sceneId);
            //System.out.println("sceneId:"+sceneId);
            String content = "";
            if (dataFlowDiagram != null && !dataFlowDiagram.getDfd1DrawioContent().isEmpty()) {
                content = dataFlowDiagram.getDfd1DrawioContent();
            }
            else {
                System.out.println("未找到数据流图形化数据");
                return;
            }

            // 清理XML内容，移除前言前的所有字符
            content = cleanXmlContent(content);
            //System.out.println(content);

            // 解析drawio格式的XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // 忽略XML声明前的注释和空白
            factory.setIgnoringComments(true);
            factory.setIgnoringElementContentWhitespace(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            try (InputStream is = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
                Document doc = builder.parse(is);
                doc.getDocumentElement().normalize();

                // 创建数据流图信息对象
                String diagramId = dataFlowDiagram.getId();
                String diagramName = scene.getName() != null ? scene.getName() : "数据流图";
                DataFlowDiagramInfo diagramInfo = new DataFlowDiagramInfo(diagramId, diagramName);

                // 使用XPath查询所有节点和连接线
                XPath xpath = XPathFactory.newInstance().newXPath();

                // 修改节点解析逻辑，提取type和value属性
                NodeList nodeList = (NodeList) xpath.evaluate(
                        "//mxCell[@vertex='1']", doc, XPathConstants.NODESET);

                for (int i = 0; i < nodeList.getLength(); i++) {
                    Node node = nodeList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {

                        Element element = (Element) node;
                        // 获取节点ID
                        String id = element.getAttribute("id");
                        // 获取节点名称（value属性）
                        String name = element.getAttribute("value");
                        //获取style
                        String style = element.getAttribute("style");
                        
                        // 跳过无名称的无效节点
                        if (name == null || name.isEmpty()) {
                            continue;
                        }
                        
                        // 根据style属性推断节点类型（因为XML中没有type属性）
                        String type = "";
                        if (style != null) {
                            if (style.contains("shape=mxgraph.dfd.start")) {
                                type = "process"; // 处理过程节点
                            } else if (style.contains("shape=partialRectangle")) {
                                type = "datastore"; // 数据存储节点
                            } else if (style.contains("html=1") && style.contains("whiteSpace=wrap") && !style.contains("shape=")) {
                                type = "externalEntity"; // 外部实体节点（没有shape属性）
                            }
                        }
                        
                        // 跳过无类型的无效节点
                        if (type.isEmpty()) {
                            System.out.println("无法识别节点类型: style=" + style + ", ID: " + id + ", name: " + name);
                            continue;
                        }

                        // 根据类型创建对应的XmlNode并添加到相应列表
                        XmlNode xmlNode = new XmlNode(id, name, type);
                        switch (type) {
                            case "externalEntity":
                                diagramInfo.getInputPins().add(xmlNode); // 数据源节点
                                break;
                            case "process":
                                diagramInfo.getOpaqueActions().add(xmlNode); // 处理过程节点
                                break;
                            case "datastore":
                                diagramInfo.getDataStoreNodes().add(xmlNode); // 数据存储节点
                                break;
                            default:
                                System.out.println("未知节点类型: " + type + ", ID: " + id);
                        }
                    }
                }

                // 修改流解析逻辑，关联节点UML ID并提取流名称
                NodeList edgeList = (NodeList) xpath.evaluate(
                        "//mxCell[@edge='1']", doc, XPathConstants.NODESET);

                // 1. 创建节点ID到类型的映射表（用于判断节点类型）
                Map<String, String> nodeIdToTypeMap = new HashMap<>();
                diagramInfo.getInputPins().forEach(n -> nodeIdToTypeMap.put(n.getId(), n.getType()));
                diagramInfo.getOpaqueActions().forEach(n -> nodeIdToTypeMap.put(n.getId(), n.getType()));
                diagramInfo.getDataStoreNodes().forEach(n -> nodeIdToTypeMap.put(n.getId(), n.getType()));

                // 2. 先创建节点ID到UML ID的映射表
                Map<String, String> nodeIdToUmlIdMap = new HashMap<>();
                // 数据源节点
                diagramInfo.getInputPins().forEach(n -> nodeIdToUmlIdMap.put(n.getId(), n.getUmlId()));
                // 处理过程节点
                diagramInfo.getOpaqueActions().forEach(n -> nodeIdToUmlIdMap.put(n.getId(), n.getUmlId()));
                // 数据存储节点
                diagramInfo.getDataStoreNodes().forEach(n -> nodeIdToUmlIdMap.put(n.getId(), n.getUmlId()));

                for (int i = 0; i < edgeList.getLength(); i++) {
                    Node edgeNode = edgeList.item(i);
                    if (edgeNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element edgeElement = (Element) edgeNode;
                        String edgeId = edgeElement.getAttribute("id");
                        String source = edgeElement.getAttribute("source");
                        String target = edgeElement.getAttribute("target");

                        // 3. 确定流类型：两个process节点之间的流为控制流，否则为数据流
                        String sourceType = nodeIdToTypeMap.getOrDefault(source, "");
                        String targetType = nodeIdToTypeMap.getOrDefault(target, "");
                        String flowType = ("process".equals(sourceType) && "process".equals(targetType))
                                ? "controlFlow"
                                : "objectFlow";

                        // 4. 查找流的文本节点获取名称（Text_Fxx节点）
                        String flowName = "";
                        NodeList childNodes = edgeElement.getChildNodes();
                        for (int j = 0; j < childNodes.getLength(); j++) {
                            Node child = childNodes.item(j);
                            if (child instanceof Element && "mxCell".equals(child.getNodeName())) {
                                Element textElement = (Element) child;
                                if ("1".equals(textElement.getAttribute("vertex"))) {
                                    flowName = textElement.getAttribute("value");
                                    break;
                                }
                            }
                        }

                        // 创建流对象
                        DataFlowDiagramInfo.XmlFlow xmlFlow = new DataFlowDiagramInfo.XmlFlow(edgeId, source, target, flowType);
                        xmlFlow.setName(flowName);

                        // 设置流的源和目标UML ID
                        xmlFlow.setSourceUmlId(nodeIdToUmlIdMap.get(source));
                        xmlFlow.setTargetUmlId(nodeIdToUmlIdMap.get(target));

                        // 5. 根据流类型添加到相应列表
                        if ("controlFlow".equals(flowType)) {
                            // 设置流的源和目标UML ID
                            xmlFlow.setSourceUmlId(nodeIdToUmlIdMap.get(source));
                            xmlFlow.setTargetUmlId(nodeIdToUmlIdMap.get(target));
                            diagramInfo.getControlFlows().add(xmlFlow);
                        } else {
                            // 设置流的源和目标UML ID
                            xmlFlow.setSourceUmlId(nodeIdToUmlIdMap.get(source));
                            xmlFlow.setTargetUmlId(nodeIdToUmlIdMap.get(target));
                            diagramInfo.getObjectFlows().add(xmlFlow);
                        }
                    }
                }

                dataFlowDiagramInfos.add(diagramInfo);
                System.out.println("成功解析数据流图: " + diagramName + ", 节点数: " +
                        (diagramInfo.getOpaqueActions().size() + diagramInfo.getDataStoreNodes().size() +
                                diagramInfo.getInputPins().size()) + ", 流数: " +
                        (diagramInfo.getObjectFlows().size() + diagramInfo.getControlFlows().size()));
            }
        } catch (ParserConfigurationException | SAXException | IOException e) {
            System.out.println("解析数据流图XML失败: " + e.getMessage());
            e.printStackTrace();
        }
        catch (Exception e) {
            System.out.println("初始化数据流信息失败: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * 在xml字符串中 找所有的 type="SwimmingLaneElement" 的节点
     *
     * @param content XML字符串
     * @return 节点ListMap
     */
    public static List<Map<String, Object>> parseLaneInnerCells(String content) {
        List<Map<String, Object>> result = new ArrayList<>();
        try (InputStream in = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            // 基础安全&兼容设置
            dbf.setNamespaceAware(false);
            dbf.setIgnoringComments(true);       // 不需要依赖注释了
            dbf.setCoalescing(true);
            dbf.setIgnoringElementContentWhitespace(true);

            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(in);

            XPathFactory xpf = XPathFactory.newInstance();
            XPath xp = xpf.newXPath();

            // 直接选取所有泳道内元素
            NodeList nodes = (NodeList) xp.evaluate("//mxCell[@type='SwimmingLaneElement']",
                    doc, XPathConstants.NODESET);

            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                Map<String, Object> map = new LinkedHashMap<>();

                // 收集 mxCell 的所有属性
                NamedNodeMap attrs = el.getAttributes();
                for (int j = 0; j < attrs.getLength(); j++) {
                    Node a = attrs.item(j);
                    map.put(a.getNodeName(), a.getNodeValue());
                }

                // 收集第一个 mxGeometry 的属性（若存在）
                NodeList geos = el.getElementsByTagName("mxGeometry");
                if (geos.getLength() > 0) {
                    Element geo = (Element) geos.item(0);
                    Map<String, String> geoMap = new LinkedHashMap<>();
                    NamedNodeMap gattrs = geo.getAttributes();
                    for (int k = 0; k < gattrs.getLength(); k++) {
                        Node ga = gattrs.item(k);
                        geoMap.put(ga.getNodeName(), ga.getNodeValue());
                    }
                    map.put("geometry", geoMap);
                }

                result.add(map);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

}
