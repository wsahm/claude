package com.sunsheen.mom.design.uml;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.*;
import org.xml.sax.InputSource;

public class SystemInteractionRuleGenerator {

    /**
     * 根据mxGraph XML数据生成系统交互操作规则标签
     *
     * @param xmlContent mxGraph XML内容字符串
     * @return 规则标签字符串
     */
    public static String generateSystemInteractionRules(String xmlContent,String s,String t) {
        StringBuilder rules = new StringBuilder();

        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xmlContent)));

            // 获取所有的mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            // 收集消息边（edge）信息
            List<Element> messageEdges = new ArrayList<>();
            Map<String, String> cellIdToMessageId = new HashMap<>();

            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String cellId = cellElement.getAttribute("id");
                String edgeValue = cellElement.getAttribute("edge");

                // 检查是否为消息边（具有source和target的边）
                String source = cellElement.getAttribute("source");
                String target = cellElement.getAttribute("target");

                if ("1".equals(edgeValue) && !source.isEmpty() && !target.isEmpty()) {
                    messageEdges.add(cellElement);
                    cellIdToMessageId.put(cellId, cellId);
                }
            }

            // 为每个消息生成规则标签
            for (int i = 0; i < messageEdges.size(); i++) {
                Element edgeElement = messageEdges.get(i);
                String edgeId = edgeElement.getAttribute("id");
                String edgeValue = edgeElement.getAttribute("value");

                // 生成规则标签
                rules.append("<SystemInteractionControl:SystemInteractionOperand ")
                        .append("xmi:id=\"_").append(UUID.randomUUID().toString().replace("-", "")).append("\" ")
                        .append("base_InteractionOperand=\"").append(t).append("\" ");

                // 添加消息引用（这里简化处理，实际可以根据需要扩展）
                if (!cellIdToMessageId.isEmpty()) {
                    rules.append("containedSystemMessages=\"");
                    int count = 0;
                    for (String messageId : cellIdToMessageId.values()) {
                        if (count > 0) rules.append(" ");
                        rules.append(messageId);
                        count++;
                    }
                    rules.append("\" ");
                }

                rules.append("subCombinedFragment=\"").append(s).append("\"/>\n");

            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error generating rules: " + e.getMessage();
        }

        return rules.toString();
    }


    // 使用示例
//    public static void main(String[] args) {
//        // 您可以将XML内容作为字符串传递给此方法
//        String xmlData = "<mxGraphModel><root><mxCell id=\"0\"/><mxCell id=\"1\" parent=\"0\"/><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-1\" value=\"调度员\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};participant=umlActor;verticalAlign=bottom;labelPosition=center;verticalLabelPosition=top;align=center;size=65;\" parent=\"1\" vertex=\"1\"><mxGeometry x=\"20\" y=\"20\" width=\"35\" height=\"532\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-2\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"c3gGPcmVIKcMR_WuLFvM-1\" vertex=\"1\"><mxGeometry x=\"12.5\" width=\"10\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-3\" value=\"UI页面\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};size=65;\" parent=\"1\" vertex=\"1\"><mxGeometry x=\"220\" y=\"20\" width=\"150\" height=\"532\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-4\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"c3gGPcmVIKcMR_WuLFvM-3\" vertex=\"1\"><mxGeometry x=\"70\" y=\"107\" width=\"10\" height=\"350\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-5\" value=\"驳回-中台服务\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};size=65;\" parent=\"1\" vertex=\"1\"><mxGeometry x=\"450\" y=\"20\" width=\"150\" height=\"532\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-6\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"c3gGPcmVIKcMR_WuLFvM-5\" vertex=\"1\"><mxGeometry x=\"70\" y=\"165\" width=\"10\" height=\"164\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-7\" value=\"驳回-后台服务\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};size=65;\" parent=\"1\" vertex=\"1\"><mxGeometry x=\"680\" y=\"20\" width=\"150\" height=\"532\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-8\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"c3gGPcmVIKcMR_WuLFvM-7\" vertex=\"1\"><mxGeometry x=\"70\" y=\"223\" width=\"10\" height=\"38\" as=\"geometry\"/></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-9\" value=\"驳回\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;endArrow=block;\" parent=\"1\" source=\"c3gGPcmVIKcMR_WuLFvM-1\" target=\"c3gGPcmVIKcMR_WuLFvM-4\" edge=\"1\"><mxGeometry relative=\"1\" as=\"geometry\"><Array as=\"points\"><mxPoint x=\"206\" y=\"127\"/></Array></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-10\" value=\"1\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"c3gGPcmVIKcMR_WuLFvM-9\" vertex=\"1\"><mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\"><mxPoint x=\"-105.5\" y=\"-7\" as=\"offset\"/></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-11\" value=\"调用“驳回”页面逻辑\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;endArrow=block;\" parent=\"1\" source=\"c3gGPcmVIKcMR_WuLFvM-4\" target=\"c3gGPcmVIKcMR_WuLFvM-6\" edge=\"1\"><mxGeometry relative=\"1\" as=\"geometry\"><Array as=\"points\"><mxPoint x=\"421\" y=\"185\"/></Array></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-12\" value=\"2\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"c3gGPcmVIKcMR_WuLFvM-11\" vertex=\"1\"><mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\"><mxPoint x=\"-120.5\" y=\"-7\" as=\"offset\"/></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-13\" value=\"调用“驳回”业务逻辑\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;endArrow=block;\" parent=\"1\" source=\"c3gGPcmVIKcMR_WuLFvM-6\" target=\"c3gGPcmVIKcMR_WuLFvM-8\" edge=\"1\"><mxGeometry relative=\"1\" as=\"geometry\"><Array as=\"points\"><mxPoint x=\"651\" y=\"243\"/></Array></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-14\" value=\"3\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"c3gGPcmVIKcMR_WuLFvM-13\" vertex=\"1\"><mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\"><mxPoint x=\"-120.5\" y=\"-7\" as=\"offset\"/></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-15\" value=\"返回“[]”数据\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;dashed=1;dashPattern=2 3;endArrow=block;\" parent=\"1\" source=\"c3gGPcmVIKcMR_WuLFvM-7\" target=\"c3gGPcmVIKcMR_WuLFvM-6\" edge=\"1\"><mxGeometry relative=\"1\" as=\"geometry\"><Array as=\"points\"><mxPoint x=\"652\" y=\"301\"/></Array></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-16\" value=\"4\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"c3gGPcmVIKcMR_WuLFvM-15\" vertex=\"1\"><mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\"><mxPoint x=\"104.5\" y=\"-7\" as=\"offset\"/></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-17\" value=\"返回“[]”数据\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;dashed=1;dashPattern=2 3;endArrow=block;\" parent=\"1\" source=\"c3gGPcmVIKcMR_WuLFvM-5\" target=\"c3gGPcmVIKcMR_WuLFvM-4\" edge=\"1\"><mxGeometry relative=\"1\" as=\"geometry\"><Array as=\"points\"><mxPoint x=\"422\" y=\"359\"/></Array></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-18\" value=\"5\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"c3gGPcmVIKcMR_WuLFvM-17\" vertex=\"1\"><mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\"><mxPoint x=\"104.5\" y=\"-7\" as=\"offset\"/></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-19\" value=\"显示“[]”信息\" style=\"curved=1;endArrow=block;rounded=0;\" parent=\"1\" source=\"c3gGPcmVIKcMR_WuLFvM-4\" target=\"c3gGPcmVIKcMR_WuLFvM-4\" edge=\"1\"><mxGeometry relative=\"1\" as=\"geometry\"><Array as=\"points\"><mxPoint x=\"350\" y=\"417\"/><mxPoint x=\"350\" y=\"447\"/></Array></mxGeometry></mxCell><mxCell id=\"c3gGPcmVIKcMR_WuLFvM-20\" value=\"6\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"c3gGPcmVIKcMR_WuLFvM-19\" vertex=\"1\"><mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\"><mxPoint x=\"-57\" y=\"-22\" as=\"offset\"/></mxGeometry></mxCell><mxCell id=\"W4_2CUkLQnyu543rZ-SQ-2\" value=\"frame\" style=\"shape=umlFrame;whiteSpace=wrap;html=1;pointerEvents=0;\" parent=\"1\" vertex=\"1\"><mxGeometry x=\"150\" y=\"630\" width=\"300\" height=\"200\" as=\"geometry\"/></mxCell><mxCell id=\"W4_2CUkLQnyu543rZ-SQ-3\" value=\"测试111\" style=\"text;html=1;align=center;verticalAlign=middle;resizable=0;points=[];autosize=1;strokeColor=none;fillColor=none;\" parent=\"1\" vertex=\"1\"><mxGeometry x=\"195\" y=\"678\" width=\"70\" height=\"30\" as=\"geometry\"/></mxCell></root></mxGraphModel>"; // 您的XML内容
//        String rules = generateSystemInteractionRules(xmlData);
//        System.out.println(rules);
//    }
}
