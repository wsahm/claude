package com.sunsheen.mom.design.uml;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.StringReader;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.xml.sax.InputSource;

/**
 * 提取XML中所有fragment元素的xmi:id属性并拼接
 */
public class FragmentIdExtractor {

    /**
     * 提取XML中operand节点下所有fragment元素的xmi:id属性，用空格拼接
     *
     * @param xmlContent XML内容字符串
     * @return 用空格分割的xmi:id字符串
     */
    public static String extractFragmentIds(String xmlContent) {
        try {
            StringBuilder validXml = new StringBuilder();
            validXml.append("<root>");
            validXml.append(xmlContent);
            validXml.append("</root>");

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(validXml.toString())));

            // 获取所有operand节点
            NodeList operandNodes = document.getElementsByTagName("operand");

            // 收集所有fragment的xmi:id
            List<String> ids = new ArrayList<>();

            // 遍历所有operand节点
            for (int i = 0; i < operandNodes.getLength(); i++) {
                Element operandElement = (Element) operandNodes.item(i);

                // 获取operand下的所有fragment子节点
                NodeList fragmentNodes = operandElement.getElementsByTagName("fragment");
                for (int j = 0; j < fragmentNodes.getLength(); j++) {
                    Element fragmentElement = (Element) fragmentNodes.item(j);
                    String id = fragmentElement.getAttribute("xmi:id");
                    if (id != null && !id.isEmpty()) {
                        ids.add(id);
                    }
                }
            }

            // 用空格拼接
            return String.join(" ", ids);

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 从给定的XML内容中提取所有xmi:id属性值并用空格拼接
     *
     * @param xmlContent XML内容字符串
     * @return 用空格拼接的所有xmi:id值
     */
    public static String extractXmiIds(String xmlContent) {
        // 使用正则表达式匹配所有xmi:id属性
        Pattern pattern = Pattern.compile("xmi:id=\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(xmlContent);

        List<String> xmiIds = new ArrayList<>();
        while (matcher.find()) {
            xmiIds.add(matcher.group(1));
        }

        // 用空格连接所有ID
        return String.join(" ", xmiIds);
    }

    /**
     * 提取XML中xmi:type="uml:InteractionOperand"元素的xmi:id属性
     *
     * @param xmlContent XML内容字符串
     * @return 第一个匹配元素的xmi:id，如果未找到则返回空字符串
     */
    public static String extractInteractionOperandId(String xmlContent) {
        try {
            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + xmlContent + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有元素节点
            NodeList allNodes = document.getElementsByTagName("*");

            // 遍历所有节点查找符合条件的元素
            for (int i = 0; i < allNodes.getLength(); i++) {
                Node node = allNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String xmiType = element.getAttribute("xmi:type");

                    // 检查是否为uml:InteractionOperand类型
                    if ("uml:InteractionOperand".equals(xmiType)) {
                        String id = element.getAttribute("xmi:id");
                        if (id != null && !id.isEmpty()) {
                            return id;
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    /**
     * 提取XML中SystemInteractionControl:SystemInteractionCombinedFragment元素的xmi:id属性
     *
     * @param xmlContent XML内容字符串
     * @return 第一个匹配元素的xmi:id，如果未找到则返回空字符串
     */
    public static String extractSystemInteractionCombinedFragmentId(String xmlContent) {
        try {
            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + xmlContent + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有元素节点
            NodeList allNodes = document.getElementsByTagName("*");

            // 遍历所有节点查找符合条件的元素
            for (int i = 0; i < allNodes.getLength(); i++) {
                Node node = allNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;

                    // 检查节点名称是否为SystemInteractionControl:SystemInteractionCombinedFragment
                    if ("SystemInteractionControl:SystemInteractionCombinedFragment".equals(node.getNodeName())) {
                        String id = element.getAttribute("xmi:id");
                        if (id != null && !id.isEmpty()) {
                            return id;
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }


    // 使用示例
    public static void main(String[] args) {
        // 示例XML内容
        String xmlData = "<fragment xmi:type=\"uml:CombinedFragment\" xmi:id=\"_CF_Reset_Operation\" name=\"重置操作组合片段\" interactionOperator=\"seq\">" +
                "<operand xmi:type=\"uml:InteractionOperand\" xmi:id=\"_OP_Reset_Success\" name=\"重置成功\">" +
                "<fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"_MSG_IKY7LGVASTJZ1X0iR4di-9\" name=\"重置\" message=\"IKY7LGVASTJZ1X0iR4di-9\"/>" +
                "<fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"_MSG_IKY7LGVASTJZ1X0iR4di-11\" name=\"重置查询表单\" message=\"IKY7LGVASTJZ1X0iR4di-11\"/>" +
                "<fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"_MSG_IKY7LGVASTJZ1X0iR4di-13\" name=\"调用“重置”业务逻辑\" message=\"IKY7LGVASTJZ1X0iR4di-13\"/>" +
                "<fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"_MSG_IKY7LGVASTJZ1X0iR4di-15\" name=\"返回“[]”数据\" message=\"IKY7LGVASTJZ1X0iR4di-15\"/>" +
                "<fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"_MSG_IKY7LGVASTJZ1X0iR4di-17\" name=\"返回“[]”数据\" message=\"IKY7LGVASTJZ1X0iR4di-17\"/>" +
                "<fragment xmi:type=\"uml:MessageOccurrenceSpecification\" xmi:id=\"_MSG_IKY7LGVASTJZ1X0iR4di-19\" name=\"显示“[]”信息\" message=\"IKY7LGVASTJZ1X0iR4di-19\"/>" +
                "<guard xmi:type=\"uml:InteractionConstraint\" xmi:id=\"_Guard_Reset_Complete\" name=\"重置操作正常完成\"/>" +
                "</operand>" +
                "</fragment>" +
                "<SystemInteractionControl:SystemInteractionCombinedFragment xmi:id=\"_Profile_CF_Reset\" base_CombinedFragment=\"_CF_Reset_Operation\" systemInteractOperand=\"_OP_Reset_Success\"/>";

        String result = extractFragmentIds(xmlData);
        System.out.println("提取的fragment IDs: " + result);
        // 输出: _MSG_IKY7LGVASTJZ1X0iR4di-9 _MSG_IKY7LGVASTJZ1X0iR4di-11 _MSG_IKY7LGVASTJZ1X0iR4di-13 _MSG_IKY7LGVASTJZ1X0iR4di-15 _MSG_IKY7LGVASTJZ1X0iR4di-17 _MSG_IKY7LGVASTJZ1X0iR4di-19
    }
}
