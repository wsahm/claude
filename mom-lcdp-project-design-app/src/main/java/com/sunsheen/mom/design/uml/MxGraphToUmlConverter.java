package com.sunsheen.mom.design.uml;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import java.io.StringReader;
import java.util.*;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.InputSource;

/**
 * 将mxGraph XML数据转换为UML CombinedFragment标签结构
 */
public class MxGraphToUmlConverter {
    static String s = generateId();
    public static String s1 = "_CF_Reset_Operation"+ s;
    public static List<String> operandList = new ArrayList<>();
    public static HashMap<String,ArrayList<String>> InteractionOperand = new HashMap<>();
    /**
     * 转换mxGraph XML为UML CombinedFragment标签
     * @param xmlContent mxGraph XML内容
     * @return UML CombinedFragment标签结构
     */
    public static String convertToUmlTags(String xmlContent) {
        StringBuilder result = new StringBuilder();
        String s = generateId();
        String s1 = "_CF_Reset_Operation"+ s;
        try {
            // 解析XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xmlContent)));
            NodeList cellNodes = document.getElementsByTagName("mxCell");
            String mainActionName = null;
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                if ("1".equals(cellElement.getAttribute("edge"))) {
                    mainActionName = cellElement.getAttribute("value");
                }
                continue;
            }

            // 构建基础CombinedFragment结构 - 修正：添加缺失的">"
            result.append("<fragment xmi:type=\"uml:CombinedFragment\" ")
                    .append("xmi:id=\"").append(s1).append("\" ") // 修正：添加缺失的引号和空格
                    .append("name=\"").append(mainActionName+"组合片段").append("\" ")
                    .append("interactionOperator=\"seq\">\n");
            operandList.add(s1);
            //String s2 = "_OP_Reset_Success" + s;
            // 创建操作数(operand)
            String s3 = generateId();
            String s4 = "_CF_Reset_Operation"+ s3;
            result.append("  <operand xmi:type=\"uml:InteractionOperand\" ")
                    .append("xmi:id=\"").append(s4).append("\" ")
                    .append("name=\"重置成功\">\n");

            // 获取所有消息边

            Map<String, String> cellValues = new HashMap<>();

            // 先收集所有cell的value
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String id = cellElement.getAttribute("id");
                String value = cellElement.getAttribute("value");
                if (id != null && !id.isEmpty() && value != null && !value.isEmpty()) {
                    cellValues.put(id, value);
                }
            }
            ArrayList<String> MessageOccurrenceSpecification = new ArrayList<>();
            // 处理边元素（消息）
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                if ("1".equals(cellElement.getAttribute("edge"))) {
                    String id = cellElement.getAttribute("id");
                    String value = cellElement.getAttribute("value");
                    String source = cellElement.getAttribute("source");
                    String target = cellElement.getAttribute("target");

                    if (value != null && !value.isEmpty()) {
                        // 创建消息事件
                        result.append("    <fragment xmi:type=\"uml:MessageOccurrenceSpecification\" ")
                                .append("xmi:id=\"_MSG_").append(id).append("\" ")
                                .append("name=\"").append(value).append("\" ")
                                .append("message=\"").append(id).append("\"/>\n");
                        MessageOccurrenceSpecification.add("_MSG_"+id);
                    }
                }
            }
            InteractionOperand.put(s4,MessageOccurrenceSpecification);

            // 添加约束条件
            result.append("    <guard xmi:type=\"uml:InteractionConstraint\" ")
                    .append("xmi:id=\"_Guard_Reset_Complete\" ")
                    .append("name=\"重置操作正常完成\"/>\n");

            // 关闭标签
            result.append("  </operand>\n");
            result.append("</fragment>\n\n");



        } catch (Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }


    private static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }
    
    /**
     * 主方法用于测试
     */
    public static void main(String[] args) {
        // 示例用法
        String xmlContent = "<mxGraphModel>\n" +
                "    <root>\n" +
                "        <mxCell id=\"0\"/>\n" +
                "        <mxCell id=\"1\" parent=\"0\"/>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-1\" value=\"调度员\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};participant=umlActor;verticalAlign=bottom;labelPosition=center;verticalLabelPosition=top;align=center;size=65;\" parent=\"1\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"20\" y=\"20\" width=\"35\" height=\"532\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-2\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"IKY7LGVASTJZ1X0iR4di-1\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"12.5\" width=\"10\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-3\" value=\"UI页面\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};size=65;\" parent=\"1\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"220\" y=\"20\" width=\"150\" height=\"532\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-4\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"IKY7LGVASTJZ1X0iR4di-3\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"70\" y=\"107\" width=\"10\" height=\"350\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-5\" value=\"重置-中台服务\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};size=65;\" parent=\"1\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"450\" y=\"20\" width=\"150\" height=\"532\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-6\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"IKY7LGVASTJZ1X0iR4di-5\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"70\" y=\"165\" width=\"10\" height=\"164\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-7\" value=\"重置-后台服务\" style=\"shape=umlLifeline;perimeter=lifelinePerimeter;whiteSpace=wrap;container=1;dropTarget=0;collapsible=0;recursiveResize=0;outlineConnect=0;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0};size=65;\" parent=\"1\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"680\" y=\"20\" width=\"150\" height=\"532\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-8\" value=\"\" style=\"points=[];perimeter=orthogonalPerimeter;outlineConnect=0;targetShapes=umlLifeline;portConstraint=eastwest;newEdgeStyle={&quot;edgeStyle&quot;:&quot;elbowEdgeStyle&quot;,&quot;elbow&quot;:&quot;vertical&quot;,&quot;curved&quot;:0,&quot;rounded&quot;:0}\" parent=\"IKY7LGVASTJZ1X0iR4di-7\" vertex=\"1\">\n" +
                "            <mxGeometry x=\"70\" y=\"223\" width=\"10\" height=\"38\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-9\" value=\"重置\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;endArrow=block;\" parent=\"1\" source=\"IKY7LGVASTJZ1X0iR4di-1\" target=\"IKY7LGVASTJZ1X0iR4di-4\" edge=\"1\">\n" +
                "            <mxGeometry relative=\"1\" as=\"geometry\">\n" +
                "                <Array as=\"points\">\n" +
                "                    <mxPoint x=\"206\" y=\"127\"/>\n" +
                "                </Array>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-10\" value=\"1\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"IKY7LGVASTJZ1X0iR4di-9\" vertex=\"1\">\n" +
                "            <mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\">\n" +
                "                <mxPoint x=\"-105.5\" y=\"-7\" as=\"offset\"/>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-11\" value=\"重置查询表单\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;endArrow=block;\" parent=\"1\" source=\"IKY7LGVASTJZ1X0iR4di-4\" target=\"IKY7LGVASTJZ1X0iR4di-6\" edge=\"1\">\n" +
                "            <mxGeometry relative=\"1\" as=\"geometry\">\n" +
                "                <Array as=\"points\">\n" +
                "                    <mxPoint x=\"421\" y=\"185\"/>\n" +
                "                </Array>\n" +
                "                <mxPoint as=\"offset\"/>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-12\" value=\"2\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"IKY7LGVASTJZ1X0iR4di-11\" vertex=\"1\">\n" +
                "            <mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\">\n" +
                "                <mxPoint x=\"-120.5\" y=\"-7\" as=\"offset\"/>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-13\" value=\"调用“重置”业务逻辑\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;endArrow=block;\" parent=\"1\" source=\"IKY7LGVASTJZ1X0iR4di-6\" target=\"IKY7LGVASTJZ1X0iR4di-8\" edge=\"1\">\n" +
                "            <mxGeometry relative=\"1\" as=\"geometry\">\n" +
                "                <Array as=\"points\">\n" +
                "                    <mxPoint x=\"651\" y=\"243\"/>\n" +
                "                </Array>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-14\" value=\"3\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"IKY7LGVASTJZ1X0iR4di-13\" vertex=\"1\">\n" +
                "            <mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\">\n" +
                "                <mxPoint x=\"-120.5\" y=\"-7\" as=\"offset\"/>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-15\" value=\"返回“[]”数据\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;dashed=1;dashPattern=2 3;endArrow=block;\" parent=\"1\" source=\"IKY7LGVASTJZ1X0iR4di-7\" target=\"IKY7LGVASTJZ1X0iR4di-6\" edge=\"1\">\n" +
                "            <mxGeometry relative=\"1\" as=\"geometry\">\n" +
                "                <Array as=\"points\">\n" +
                "                    <mxPoint x=\"652\" y=\"301\"/>\n" +
                "                </Array>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-16\" value=\"4\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"IKY7LGVASTJZ1X0iR4di-15\" vertex=\"1\">\n" +
                "            <mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\">\n" +
                "                <mxPoint x=\"104.5\" y=\"-7\" as=\"offset\"/>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-17\" value=\"返回“[]”数据\" style=\"verticalAlign=bottom;edgeStyle=elbowEdgeStyle;elbow=vertical;curved=0;rounded=0;dashed=1;dashPattern=2 3;endArrow=block;\" parent=\"1\" source=\"IKY7LGVASTJZ1X0iR4di-5\" target=\"IKY7LGVASTJZ1X0iR4di-4\" edge=\"1\">\n" +
                "            <mxGeometry relative=\"1\" as=\"geometry\">\n" +
                "                <Array as=\"points\">\n" +
                "                    <mxPoint x=\"422\" y=\"359\"/>\n" +
                "                </Array>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-18\" value=\"5\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"IKY7LGVASTJZ1X0iR4di-17\" vertex=\"1\">\n" +
                "            <mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\">\n" +
                "                <mxPoint x=\"104.5\" y=\"-7\" as=\"offset\"/>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-19\" value=\"显示“[]”信息\" style=\"curved=1;endArrow=block;rounded=0;\" parent=\"1\" source=\"IKY7LGVASTJZ1X0iR4di-4\" target=\"IKY7LGVASTJZ1X0iR4di-4\" edge=\"1\">\n" +
                "            <mxGeometry relative=\"1\" as=\"geometry\">\n" +
                "                <Array as=\"points\">\n" +
                "                    <mxPoint x=\"350\" y=\"417\"/>\n" +
                "                    <mxPoint x=\"350\" y=\"447\"/>\n" +
                "                </Array>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"IKY7LGVASTJZ1X0iR4di-20\" value=\"6\" style=\"ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;\" parent=\"IKY7LGVASTJZ1X0iR4di-19\" vertex=\"1\">\n" +
                "            <mxGeometry width=\"14\" height=\"14\" relative=\"1\" as=\"geometry\">\n" +
                "                <mxPoint x=\"-57\" y=\"-22\" as=\"offset\"/>\n" +
                "            </mxGeometry>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"zwbUIqWjlbTT7rDVntnS-1\" value=\"frame\" style=\"shape=umlFrame;whiteSpace=wrap;html=1;pointerEvents=0;\" vertex=\"1\" parent=\"1\">\n" +
                "            <mxGeometry x=\"110\" y=\"570\" width=\"300\" height=\"200\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "        <mxCell id=\"zwbUIqWjlbTT7rDVntnS-2\" value=\"test\" style=\"text;html=1;align=center;verticalAlign=middle;resizable=0;points=[];autosize=1;strokeColor=none;fillColor=none;\" vertex=\"1\" parent=\"1\">\n" +
                "            <mxGeometry x=\"200\" y=\"608\" width=\"40\" height=\"30\" as=\"geometry\"/>\n" +
                "        </mxCell>\n" +
                "    </root>\n" +
                "</mxGraphModel>";
                           
        System.out.println(convertToUmlTags(xmlContent));
    }
}
