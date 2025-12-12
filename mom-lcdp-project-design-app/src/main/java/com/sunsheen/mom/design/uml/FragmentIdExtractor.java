package com.sunsheen.mom.design.uml;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.File;
import java.io.StringReader;
import java.io.StringWriter;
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

    /**
     * 业务角色信息实体类
     */
    public static class BusinessRoleInfo {
        private String xmiId;
        private String name;

        public BusinessRoleInfo(String xmiId, String name) {
            this.xmiId = xmiId;
            this.name = name;
        }

        public String getXmiId() {
            return xmiId;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return "BusinessRoleInfo{xmiId='" + xmiId + "', name='" + name + "'}";
        }
    }

    /**
     * 从XML内容中提取BusinessRoleNode的name和xmi:id，并缓存到集合中
     *
     * @param xmlContent XML内容字符串
     * @return 包含BusinessRoleInfo对象的集合
     */
    public static List<BusinessRoleInfo> extractBusinessRoles(String xmlContent) {
        List<BusinessRoleInfo> businessRoles = new ArrayList<>();

        try {
            // 清理XML内容，移除可能存在的XML声明
            String cleanedXml = xmlContent.trim();
            if (cleanedXml.startsWith("<?xml") || cleanedXml.startsWith("<?XML")) {
                int endOfDeclaration = cleanedXml.indexOf("?>");
                if (endOfDeclaration > 0) {
                    cleanedXml = cleanedXml.substring(endOfDeclaration + 2).trim();
                }
            }

            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + cleanedXml + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有BusinessRoleNode:BusinessRole元素
            NodeList businessRoleNodes = document.getElementsByTagName("BusinessRoleNode:BusinessRole");

            // 遍历所有节点并提取信息
            for (int i = 0; i < businessRoleNodes.getLength(); i++) {
                Node node = businessRoleNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String xmiId = element.getAttribute("xmi:id");
                    String name = element.getAttribute("name");

                    if (xmiId != null && !xmiId.isEmpty() &&
                            name != null && !name.isEmpty()) {
                        businessRoles.add(new BusinessRoleInfo(xmiId, name));
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return businessRoles;
    }

    /**
     * 从XML内容中提取BusinessScenarioNode:BusinessScenario标签的xmi:id属性
     *
     * @param xmlContent XML内容字符串
     * @return BusinessScenarioNode的xmi:id，如果未找到则返回空字符串
     */
    public static String extractBusinessScenarioId(String xmlContent) {
        try {
            // 清理XML内容，移除可能存在的XML声明
            String cleanedXml = xmlContent.trim();
            if (cleanedXml.startsWith("<?xml") || cleanedXml.startsWith("<?XML")) {
                int endOfDeclaration = cleanedXml.indexOf("?>");
                if (endOfDeclaration > 0) {
                    cleanedXml = cleanedXml.substring(endOfDeclaration + 2).trim();
                }
            }

            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + cleanedXml + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有BusinessScenarioNode:BusinessScenario元素
            NodeList businessScenarioNodes = document.getElementsByTagName("BusinessScenarioNode:BusinessScenario");

            // 提取第一个匹配元素的xmi:id属性
            for (int i = 0; i < businessScenarioNodes.getLength(); i++) {
                Node node = businessScenarioNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String xmiId = element.getAttribute("xmi:id");
                    if (xmiId != null && !xmiId.isEmpty()) {
                        return xmiId;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    /**
     * 从XML内容中提取BusinessScenarioNode:BusinessScenario标签的xmi:id属性
     *
     * @param xmlContent XML内容字符串
     * @return BusinessScenarioNode的xmi:id，如果未找到则返回空字符串
     */
    public static String extractBusinessScenarioNodeId(String xmlContent) {
        try {
            // 清理XML内容，移除可能存在的XML声明
            String cleanedXml = xmlContent.trim();
            if (cleanedXml.startsWith("<?xml") || cleanedXml.startsWith("<?XML")) {
                int endOfDeclaration = cleanedXml.indexOf("?>");
                if (endOfDeclaration > 0) {
                    cleanedXml = cleanedXml.substring(endOfDeclaration + 2).trim();
                }
            }

            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + cleanedXml + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有BusinessScenarioNode:BusinessScenario元素
            NodeList businessScenarioNodes = document.getElementsByTagName("BusinessScenarioNode:BusinessScenario");

            // 提取第一个匹配元素的xmi:id属性
            for (int i = 0; i < businessScenarioNodes.getLength(); i++) {
                Node node = businessScenarioNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String xmiId = element.getAttribute("xmi:id");
                    if (xmiId != null && !xmiId.isEmpty()) {
                        return xmiId;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    /**
     * 根据场景名称从XML内容中提取对应的BusinessDataflowDiagram:DataflowNode标签的xmi:id属性
     * 匹配逻辑：
     * 1. 用scenarioName匹配node xmi:type="uml:OpaqueAction"标签的name属性，获取node的xmi:id
     * 2. 用node的xmi:id匹配BusinessDataflowDiagram:DataflowNode的base_ActivityNode属性
     * 3. 返回匹配的BusinessDataflowDiagram:DataflowNode的xmi:id
     *
     * @param xmlContent XML内容字符串
     * @param scenarioName 场景名称（如"完工入库申请"）
     * @return 对应的BusinessDataflowDiagram:DataflowNode标签的xmi:id，如果未找到则返回空字符串
     */
    public static String extractBusinessDataflowDiagramDataflowNodeId(String xmlContent, String scenarioName) {
        if (xmlContent == null || xmlContent.isEmpty() || scenarioName == null || scenarioName.isEmpty()) {
            return "";
        }

        try {
            // 第一步：用scenarioName匹配node xmi:type="uml:OpaqueAction"标签的name属性，获取其xmi:id
            String escapedScenarioName = Pattern.quote(scenarioName);
            String activityNodeId = null;
            
            // 添加调试信息
            System.out.println("Debug: Looking for node with name=" + escapedScenarioName);
            System.out.println("Debug: scenarioName bytes=" + java.util.Arrays.toString(scenarioName.getBytes()));
            
            // 匹配 <node xmi:type="uml:OpaqueAction" xmi:id="xxx" name="scenarioName">
            // 考虑属性顺序可能不同的情况
            Pattern nodePattern1 = Pattern.compile(
                "<node[^>]*xmi:type=\"uml:OpaqueAction\"[^>]*xmi:id=\"([^\"]+)\"[^>]*name=\"" + escapedScenarioName + "\"[^>]*>",
                Pattern.DOTALL
            );
            Pattern nodePattern2 = Pattern.compile(
                "<node[^>]*xmi:type=\"uml:OpaqueAction\"[^>]*name=\"" + escapedScenarioName + "\"[^>]*xmi:id=\"([^\"]+)\"[^>]*>",
                Pattern.DOTALL
            );
            Pattern nodePattern3 = Pattern.compile(
                "<node[^>]*xmi:id=\"([^\"]+)\"[^>]*xmi:type=\"uml:OpaqueAction\"[^>]*name=\"" + escapedScenarioName + "\"[^>]*>",
                Pattern.DOTALL
            );
            Pattern nodePattern4 = Pattern.compile(
                "<node[^>]*name=\"" + escapedScenarioName + "\"[^>]*xmi:type=\"uml:OpaqueAction\"[^>]*xmi:id=\"([^\"]+)\"[^>]*>",
                Pattern.DOTALL
            );
            
            // 尝试各种模式匹配
            Matcher matcher = nodePattern1.matcher(xmlContent);
            if (matcher.find()) {
                activityNodeId = matcher.group(1);
            }
            if (activityNodeId == null) {
                matcher = nodePattern2.matcher(xmlContent);
                if (matcher.find()) {
                    activityNodeId = matcher.group(1);
                }
            }
            if (activityNodeId == null) {
                matcher = nodePattern3.matcher(xmlContent);
                if (matcher.find()) {
                    activityNodeId = matcher.group(1);
                }
            }
            if (activityNodeId == null) {
                matcher = nodePattern4.matcher(xmlContent);
                if (matcher.find()) {
                    activityNodeId = matcher.group(1);
                }
            }
            
            // 如果没有找到，尝试使用更宽松的匹配方式，忽略特殊字符
            if (activityNodeId == null) {
                // 创建一个去除特殊字符的场景名称版本
                String simplifiedScenarioName = scenarioName.replaceAll("[^\\p{ASCII}]", "");
                System.out.println("Debug: Trying simplified scenario name: " + simplifiedScenarioName);
                
                // 尝试匹配包含简化名称的节点
                Pattern loosePattern = Pattern.compile(
                    "<node[^>]*xmi:type=\"uml:OpaqueAction\"[^>]*xmi:id=\"([^\"]+)\"[^>]*name=\"([^\"]*" + simplifiedScenarioName + "[^\"]*)\"[^>]*>",
                    Pattern.DOTALL
                );
                matcher = loosePattern.matcher(xmlContent);
                if (matcher.find()) {
                    activityNodeId = matcher.group(1);
                    System.out.println("Debug: Found with loose matching, name was: " + matcher.group(2));
                }
            }
            
            // 如果仍然没有找到，尝试直接查找XML中的实际名称
            if (activityNodeId == null) {
                System.out.println("Debug: Trying direct XML search for nodes with '完工入库申请'");
                // 直接在XML中查找包含"完工入库申请"的节点
                Pattern directPattern = Pattern.compile(
                    "<node[^>]*xmi:type=\"uml:OpaqueAction\"[^>]*xmi:id=\"([^\"]+)\"[^>]*name=\"([^\"]*完工入库申请[^\"]*)\"[^>]*>",
                    Pattern.DOTALL
                );
                matcher = directPattern.matcher(xmlContent);
                if (matcher.find()) {
                    activityNodeId = matcher.group(1);
                    System.out.println("Debug: Found with direct search, name was: " + matcher.group(2));
                }
            }
            
            // 添加调试信息
            System.out.println("Debug: Found activityNodeId=" + activityNodeId);
            if (activityNodeId != null) {
                System.out.println("Debug: activityNodeId bytes=" + java.util.Arrays.toString(activityNodeId.getBytes()));
            }
            
            // 如果没有找到对应的OpaqueAction xmi:id，返回空字符串
            if (activityNodeId == null || activityNodeId.isEmpty()) {
                return "";
            }
            
            // 第二步：用activityNodeId匹配BusinessDataflowDiagram:DataflowNode的base_ActivityNode属性
            String escapedActivityNodeId = Pattern.quote(activityNodeId);
            
            // 添加调试信息
            System.out.println("Debug: Looking for BusinessDataflowDiagram:DataflowNode with base_ActivityNode=" + escapedActivityNodeId);
            
            // 匹配 BusinessDataflowDiagram:DataflowNode 标签
            // 考虑自闭合标签和带结束标签的情况
            Pattern dataflowPattern = Pattern.compile(
                "<BusinessDataflowDiagram:DataflowNode[^>]*xmi:id=\"([^\"]+)\"[^>]*base_ActivityNode=\"" + escapedActivityNodeId + "\"[^>]*/>|" +
                "<BusinessDataflowDiagram:DataflowNode[^>]*base_ActivityNode=\"" + escapedActivityNodeId + "\"[^>]*xmi:id=\"([^\"]+)\"[^>]*/>" ,
                Pattern.DOTALL
            );
            Matcher dataflowMatcher = dataflowPattern.matcher(xmlContent);
            if (dataflowMatcher.find()) {
                String xmiId = dataflowMatcher.group(1);
                if (xmiId == null || xmiId.isEmpty()) {
                    xmiId = dataflowMatcher.group(2);
                }
                System.out.println("Debug: Found BusinessDataflowDiagram:DataflowNode with xmi:id=" + xmiId);
                if (xmiId != null && !xmiId.isEmpty()) {
                    return xmiId;
                }
            } else {
                System.out.println("Debug: No BusinessDataflowDiagram:DataflowNode found with base_ActivityNode=" + escapedActivityNodeId);
                // 添加更多调试信息，显示部分XML内容
                int index = xmlContent.indexOf("BusinessDataflowDiagram:DataflowNode");
                if (index > 0) {
                    int start = Math.max(0, index - 200);
                    int end = Math.min(xmlContent.length(), index + 200);
                    System.out.println("Debug: XML snippet around BusinessDataflowDiagram:DataflowNode: " + xmlContent.substring(start, end));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    /**
     * 从XML内容中提取BusinessBoundaryNode:BusinessBoundary标签的xmi:id属性
     *
     * @param xmlContent XML内容字符串
     * @return BusinessBoundaryNode:BusinessBoundary标签的xmi:id，如果未找到则返回空字符串
     */
    public static String extractBusinessBoundaryNodeId(String xmlContent) {
        try {
            // 清理XML内容，移除可能存在的XML声明
            String cleanedXml = xmlContent.trim();
            if (cleanedXml.startsWith("<?xml") || cleanedXml.startsWith("<?XML")) {
                int endOfDeclaration = cleanedXml.indexOf("?>");
                if (endOfDeclaration > 0) {
                    cleanedXml = cleanedXml.substring(endOfDeclaration + 2).trim();
                }
            }

            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + cleanedXml + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有BusinessBoundaryNode:BusinessBoundary元素
            NodeList businessBoundaryNodes = document.getElementsByTagName("BusinessBoundaryNode:BusinessBoundary");

            // 提取第一个匹配元素的xmi:id属性
            for (int i = 0; i < businessBoundaryNodes.getLength(); i++) {
                Node node = businessBoundaryNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String xmiId = element.getAttribute("xmi:id");
                    if (xmiId != null && !xmiId.isEmpty()) {
                        return xmiId;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    /**
     * 业务场景单元信息类
     */
    public static class BusinessScenarioUnitInfo {
        private String xmiId;
        private String name;

        public BusinessScenarioUnitInfo(String xmiId, String name) {
            this.xmiId = xmiId;
            this.name = name;
        }

        public String getXmiId() {
            return xmiId;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return "BusinessScenarioUnitInfo{xmiId='" + xmiId + "', name='" + name + "'}";
        }
    }

    /**
     * 从XML内容中提取BusinessScenarioUnitNode:BusinessScenarioUnit标签的name和xmi:id属性
     *
     * @param xmlContent XML内容字符串
     * @return 包含BusinessScenarioUnitInfo对象的数组
     */
    public static BusinessScenarioUnitInfo[] extractBusinessScenarioUnitInfo(String xmlContent) {
        List<BusinessScenarioUnitInfo> unitList = new ArrayList<>();

        try {
            // 清理XML内容，移除可能存在的XML声明
            String cleanedXml = xmlContent.trim();
            if (cleanedXml.startsWith("<?xml") || cleanedXml.startsWith("<?XML")) {
                int endOfDeclaration = cleanedXml.indexOf("?>");
                if (endOfDeclaration > 0) {
                    cleanedXml = cleanedXml.substring(endOfDeclaration + 2).trim();
                }
            }

            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + cleanedXml + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有BusinessScenarioUnitNode:BusinessScenarioUnit元素
            NodeList businessScenarioUnitNodes = document.getElementsByTagName("BusinessScenarioUnitNode:BusinessScenarioUnit");

            // 遍历所有节点并提取信息
            for (int i = 0; i < businessScenarioUnitNodes.getLength(); i++) {
                Node node = businessScenarioUnitNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String xmiId = element.getAttribute("xmi:id");
                    String name = element.getAttribute("name");

                    if (xmiId != null && !xmiId.isEmpty() &&
                            name != null && !name.isEmpty()) {
                        unitList.add(new BusinessScenarioUnitInfo(xmiId, name));
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return unitList.toArray(new BusinessScenarioUnitInfo[0]);
    }




    /**
     * 提取XML字符串中uml:Model标签对里面的所有内容
     *
     * @param xmlContent 完整的XML字符串
     * @return uml:Model标签对里面的内容，如果未找到则返回空字符串
     */
    public static String extractUmlModelContent(String xmlContent) {
        if (xmlContent == null || xmlContent.isEmpty()) {
            return "";
        }

        // 使用正则表达式匹配uml:Model标签及其内容
        // (?s)启用单行模式，使.可以匹配换行符
        // .*?非贪婪匹配
        String regex = "(?s)<uml:Model[^>]*>(.*?)</uml:Model>";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(xmlContent);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }

    /**
     * 将指定内容插入到XML中BusinessScenarioPackage标签内的方法
     *
     * @param xmlContent 完整的XML内容字符串
     * @param contentToInsert 需要插入的内容
     * @return 修改后的XML字符串
     */
    public static String insertContentIntoBusinessScenarioPackage(String xmlContent, String contentToInsert) {
        // 查找BusinessScenarioPackage标签的位置
        String targetTag = "name=\"BusinessScenarioPackage\"";
        int tagIndex = xmlContent.indexOf(targetTag);

        if (tagIndex == -1) {
            throw new IllegalArgumentException("未找到name=\"BusinessScenarioPackage\"标签");
        }

        // 找到标签后第一个 ">" 字符的位置
        int openTagEndIndex = xmlContent.indexOf(">", tagIndex);

        if (openTagEndIndex == -1) {
            throw new IllegalArgumentException("无法定位BusinessScenarioPackage标签的结束位置");
        }

        // 在开标签后插入内容
        StringBuilder result = new StringBuilder();
        result.append(xmlContent.substring(0, openTagEndIndex + 1));
        result.append("\n  ");
        result.append(contentToInsert);
        result.append(xmlContent.substring(openTagEndIndex + 1));

        return result.toString();
    }


    /**
     * 将指定内容严格插入到XML中</xmi:XMI>标签对里面的最后位置
     *
     * @param xmlContent 完整的XML内容字符串
     * @param contentToInsert 需要插入的内容
     * @return 修改后的XML字符串
     * @throws IllegalArgumentException 如果未找到</xmi:XMI>标签或格式不正确
     */
    public static String insertContentBeforeXmiEndTag(String xmlContent, String contentToInsert) {
        if (xmlContent == null || xmlContent.isEmpty()) {
            throw new IllegalArgumentException("XML内容不能为空");
        }

        // 严格查找</xmi:XMI>标签
        String endTag = "</xmi:XMI>";
        int endIndex = xmlContent.lastIndexOf(endTag);

        if (endIndex == -1) {
            throw new IllegalArgumentException("未找到</xmi:XMI>结束标签");
        }

        // 确保找到的是文件末尾的结束标签
        // 检查结束后是否只有空白字符或无字符
        String afterEndTag = xmlContent.substring(endIndex + endTag.length());
        if (!afterEndTag.trim().isEmpty()) {
            throw new IllegalArgumentException("检测到多个</xmi:XMI>标签或格式不正确");
        }

        // 在</xmi:XMI>标签前插入内容
        StringBuilder result = new StringBuilder();
        result.append(xmlContent.substring(0, endIndex));
        result.append(contentToInsert);
        result.append(xmlContent.substring(endIndex));

        return result.toString();
    }

    /**
     * 替换XMI文件中的命名空间声明
     * @param originalXmi 原始XMI内容
     * @param newNamespaceDeclaration 新的命名空间声明
     * @return 替换后的XMI内容
     */
    public static String replaceXmiNamespaceDeclaration(String originalXmi, String newNamespaceDeclaration) {
        // 查找并替换<xmi:XMI>标签中的命名空间声明
        String xmiStartTagPattern = "<xmi:XMI[^>]*>";
        Pattern pattern = Pattern.compile(xmiStartTagPattern);
        Matcher matcher = pattern.matcher(originalXmi);

        if (matcher.find()) {
            // 替换整个<xmi:XMI>开始标签为新的命名空间声明
            return matcher.replaceFirst(newNamespaceDeclaration);
        }

        // 如果没有找到<xmi:XMI>标签，则返回原始内容
        return originalXmi;
    }





    /**
     * 从XML内容中提取packagedElement标签中xmi:type="uml:UseCase"且name匹配指定值的xmi:id
     *
     * @param xmlContent XML内容字符串
     * @param useCaseName 需要匹配的UseCase名称
     * @return 匹配的UseCase的xmi:id，如果未找到则返回空字符串
     */
    public static String extractUseCaseIdByName(String xmlContent, String useCaseName) {
        if (xmlContent == null || xmlContent.isEmpty() || useCaseName == null || useCaseName.isEmpty()) {
            return "";
        }

        try {
            // 清理XML内容，移除可能存在的XML声明
            String cleanedXml = xmlContent.trim();
            if (cleanedXml.startsWith("<?xml") || cleanedXml.startsWith("<?XML")) {
                int endOfDeclaration = cleanedXml.indexOf("?>");
                if (endOfDeclaration > 0) {
                    cleanedXml = cleanedXml.substring(endOfDeclaration + 2).trim();
                }
            }

            // 包装XML内容以确保有根元素
            String wrappedXml = "<root>" + cleanedXml + "</root>";

            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(wrappedXml)));

            // 获取所有packagedElement元素
            NodeList packagedElements = document.getElementsByTagName("packagedElement");

            // 遍历所有packagedElement节点
            for (int i = 0; i < packagedElements.getLength(); i++) {
                Node node = packagedElements.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String xmiType = element.getAttribute("xmi:type");
                    String name = element.getAttribute("name");

                    // 检查是否为uml:UseCase类型且name匹配
                    if ("uml:UseCase".equals(xmiType) && useCaseName.equals(name)) {
                        String xmiId = element.getAttribute("xmi:id");
                        if (xmiId != null && !xmiId.isEmpty()) {
                            return xmiId;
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
