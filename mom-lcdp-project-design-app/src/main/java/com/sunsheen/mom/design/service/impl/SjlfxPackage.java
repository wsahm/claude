package com.sunsheen.mom.design.service.impl;

import com.sunsheen.mom.design.pojo.entity.DataFlowDiagram;
import com.sunsheen.mom.design.pojo.entity.FlowDiagramTotal;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.repository.DataFlowDiagramRepository;
import com.sunsheen.mom.design.repository.FlowDiagramTotalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.hutool.core.text.CharSequenceUtil.removeSuffix;
import static com.sunsheen.mom.design.service.impl.XmlModelServiceImpl.parseLaneInnerCells;
@Component
public class SjlfxPackage {

    @Autowired
    private FlowDiagramTotalRepository flowDiagramTotalRepository;
    @Autowired
    private DataFlowDiagramRepository dataFlowDiagramRepository;
    StringBuilder xmlBuilder = new StringBuilder();
    List<String> opaqueAction_xml_list = new ArrayList<>();
    public String sjlfx(Scene scene){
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

    private String generateDataFlowPackage(String sceneId) {
        dataFlowDiagramInfos.clear();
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
            String result2 = removeSuffix(umlId, "_DataNode_0");
            packageBuilder.append("        <node xmi:type=\"uml:InputPin\" xmi:id=\"").append(result2).append("\" name=\"").append(escapeXml(node.getName())).append("\"/>\n");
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
                        .append(edgeSource)
                        .append("\" target=\"")
                        .append(edgeTarget)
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

        if (diagramContent == null || diagramContent.isEmpty()) {
            return edges;
        }

        try {
            // 创建DocumentBuilderFactory和DocumentBuilder
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            // 解析XML内容
            Document document = builder.parse(new InputSource(new StringReader(diagramContent)));
            document.getDocumentElement().normalize();

            // 使用XPath查找所有edge="1"的mxCell元素
            XPath xpath = XPathFactory.newInstance().newXPath();
            NodeList edgeNodeList = (NodeList) xpath.evaluate(
                    "//mxCell[@edge='1']",
                    document,
                    XPathConstants.NODESET
            );

            // 遍历找到的连线节点
            for (int i = 0; i < edgeNodeList.getLength(); i++) {
                Element element = (Element) edgeNodeList.item(i);

                // 创建连线对象
                DataFlowEdge edge = new DataFlowEdge();

                // 获取基本属性
                edge.setId(element.getAttribute("id"));
                edge.setSource(element.getAttribute("source"));
                edge.setTarget(element.getAttribute("target"));

                // 获取样式信息
                edge.setStyle(element.getAttribute("style"));

                // 解析连接点信息（如果存在）
                parseEdgeGeometry(element, edge);

                edges.add(edge);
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



}
