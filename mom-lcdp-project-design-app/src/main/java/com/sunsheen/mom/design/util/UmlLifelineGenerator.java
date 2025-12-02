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

    // 存储mxCell id到lifeline xmi:id的映射（静态变量，供其他类使用）
    private static Map<String, String> mxCellToLifelineIdMap = new HashMap<>();
    
    /**
     * 获取mxCell id到lifeline xmi:id的映射
     * @return mxCell id到lifeline xmi:id的映射
     */
    public static Map<String, String> getMxCellToLifelineIdMap() {
        return new HashMap<>(mxCellToLifelineIdMap);
    }
    
    /**
     * 解析XML内容并生成UML Lifeline标签
     * @param xmlContent 用例.xml格式的XML内容
     * @return UML Lifeline标签字符串
     */
    public static Map<String, String> generateLifelineTags(String xmlContent) {
        return generateLifelineTags(xmlContent, null);
    }
    
    /**
     * 解析XML内容并生成UML Lifeline标签（带coveredBy属性）
     * @param xmlContent 用例.xml格式的XML内容
     * @param mxCellToCoveredByMap mxCell id到fragment xmi:id列表的映射
     * @return UML Lifeline标签字符串
     */
    public static Map<String, String> generateLifelineTags(String xmlContent, Map<String, List<String>> mxCellToCoveredByMap) {
        Map<String, String> resultMap = new HashMap<>();
        StringBuilder result = new StringBuilder();
        String personnelId = ""; // 修改为单个String而非StringBuilder
        StringBuilder uiIds = new StringBuilder();
        StringBuilder middleServiceIds = new StringBuilder();
        StringBuilder backendServiceIds = new StringBuilder();
        StringBuilder entityIds = new StringBuilder(); // 实体对象类型
        
        // 清空并重新构建映射
        mxCellToLifelineIdMap.clear();

        try {
            // 解析XML内容
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xmlContent)));

            // 获取所有mxCell节点
            NodeList cellNodes = document.getElementsByTagName("mxCell");

            // 用于存储已处理的lifeline名称，避免重复
            List<String> processedLifelines = new ArrayList<>();

            // 标记是否已经找到第一个人员lifeline
            boolean firstPersonnelFound = false;

            // 遍历所有节点查找lifeline
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                String mxCellId = cellElement.getAttribute("id"); // 获取mxCell的id
                String style = cellElement.getAttribute("style");
                String value = cellElement.getAttribute("value");
                String vertex = cellElement.getAttribute("vertex");

                // 检查是否为lifeline节点（包含umlLifeline样式且有值）
                if ("1".equals(vertex) && style != null && style.contains("shape=umlLifeline") &&
                        value != null && !value.isEmpty() && !processedLifelines.contains(value)) {

                    // 生成随机ID
                    String lifelineId = "_Lifeline_" + generateId();
                    
                    // 记录mxCell id到lifeline xmi:id的映射
                    mxCellToLifelineIdMap.put(mxCellId, lifelineId);

                    // 生成Lifeline标签（包含coveredBy属性）
                    result.append("<lifeline xmi:type=\"uml:Lifeline\" xmi:id=\"")
                            .append(lifelineId)
                            .append("\" name=\"")
                            .append(value)
                            .append("\"");
                    
                    // 添加coveredBy属性（使用mxCell id查找）
                    if (mxCellToCoveredByMap != null && mxCellToCoveredByMap.containsKey(mxCellId)) {
                        List<String> coveredByIds = mxCellToCoveredByMap.get(mxCellId);
                        if (coveredByIds != null && !coveredByIds.isEmpty()) {
                            result.append(" coveredBy=\"")
                                  .append(String.join(" ", coveredByIds))
                                  .append("\"");
                        }
                    }
                    
                    result.append("/>\n");

                    // 根据名称特征分类存储不同类型的lifeline ID
                    if (isPersonnel(value)) {
                        // 只取第一个人员lifeline ID
                        if (!firstPersonnelFound) {
                            personnelId = lifelineId;
                            firstPersonnelFound = true;
                        }
                    } else if (value.contains("页面")) {
                        if (uiIds.length() > 0) {
                            uiIds.append(",");
                        }
                        uiIds.append(lifelineId);
                    } else if (value.contains("中台服务")) {
                        if (middleServiceIds.length() > 0) {
                            middleServiceIds.append(",");
                        }
                        middleServiceIds.append(lifelineId);
                    } else if (value.contains("后台服务")) {
                        if (backendServiceIds.length() > 0) {
                            backendServiceIds.append(",");
                        }
                        backendServiceIds.append(lifelineId);
                    } else if (value.contains("实体")) {
                        // 实体对象类型
                        if (entityIds.length() > 0) {
                            entityIds.append(",");
                        }
                        entityIds.append(lifelineId);
                    }

                    // 记录已处理的lifeline名称
                    processedLifelines.add(value);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // 将结果放入返回Map中，只存储xmi:id
        resultMap.put("xml", result.toString());
        resultMap.put("人员", personnelId); // 直接放入单个ID
        resultMap.put("ui", uiIds.toString());
        resultMap.put("中台服务", middleServiceIds.toString());
        resultMap.put("后台服务", backendServiceIds.toString());
        resultMap.put("实体", entityIds.toString());

        return resultMap;
    }



    /**
     * 判断是否为人员类型
     * @param value lifeline名称
     * @return 是否为人员
     */
    private static boolean isPersonnel(String value) {
        // 定义明显的非人员实体关键词
        String[] nonPersonKeywords = {"页面", "服务", "接口", "数据库", "系统", "模块", "组件", "中台", "后台", "实体"};

        // 如果包含非人员关键词，则不是人员
        for (String keyword : nonPersonKeywords) {
            if (value.contains(keyword)) {
                return false;
            }
        }

        // 不包含非人员关键词，认为是人员
        return true;
    }





}