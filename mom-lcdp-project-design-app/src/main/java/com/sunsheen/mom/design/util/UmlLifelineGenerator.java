package com.sunsheen.mom.design.util;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import org.xml.sax.InputSource;

import java.util.*;

/**
 * UML Lifeline标签生成器
 */
public class UmlLifelineGenerator {
    
    /**
     * 生成ID的辅助方法
     * @return 随机ID字符串
     */
    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }

    /**
     * 解析XML内容并生成UML Lifeline标签
     * @param xmlContent 用例.xml格式的XML内容
     * @return UML Lifeline标签字符串
     */
    public static String generateLifelineTags(String xmlContent) {
        StringBuilder result = new StringBuilder();

        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xmlContent)));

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

                    // 生成随机ID
                    String lifelineId = "_Lifeline_" + generateId();

                    // 生成Lifeline标签
                    result.append("<lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"")
                            .append(lifelineId)
                            .append("\" name=\"")
                            .append(value)
                            .append("\"/>\n");

                    // 记录已处理的lifeline名称
                    processedLifelines.add(value);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result.toString();
    }




}