package com.sunsheen.mom.design.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.constants.DrawioConstants;
import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import com.sunsheen.mom.design.pojo.entity.drawio.UseCase;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class DrawioParser {

    private final ObjectMapper objectMapper;

    public DrawioParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // 获取图中角色
    public List<Actor> getActors(String useCaseDiagramContent){
        List<Actor> actorList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(useCaseDiagramContent);
        if (mxCellList == null) {
            return null;
        }
        for (Element mxCell : mxCellList) {
            // type属性
            String cellType = mxCell.getAttributeValue("type");
            if ("actor".equals(cellType)) {
                Actor actor = new Actor();
                // 基础属性
                actor.setId(mxCell.getAttributeValue("id"));
                actor.setName(mxCell.getAttributeValue("value"));
                // 坐标尺寸
                Element geometryElement = mxCell.getChild("mxGeometry");
                if (geometryElement != null) {
//                                actor.setX(parseIntSafe(geometryElement.getAttributeValue("x")));
                }
                // 检查是否已存在相同名称的角色，避免重复添加
                boolean isDuplicate = false;
                for (Actor existingActor : actorList) {
                    if (existingActor.getName() != null && existingActor.getName().equals(actor.getName())) {
                        isDuplicate = true;
                        break;
                    }
                }
                if (!isDuplicate) {
                    actorList.add(actor);
                }
            }
        }
        return actorList;
    }

    /**
     * 通用 获取连接向上 level 层的元素
     */
    public Element getParentByLevel(Element element, Map<String, Element> elementMap, int level) {
        Element currentElement = element;
        for (int i = 0; i < level; i++) {
            if (currentElement == null) {
                return null;
            }
            currentElement = getPreviousElement(currentElement, elementMap);
        }
        return currentElement;
    }

    /**
     * 通用 获取连接向上 level 层的元素
     */
    public Element getParentByLevel(Element element,String diagramContent,int level) {
        Map<String, Element> elementMap = getelementMap(diagramContent);
        Element currentElement = element;
        for (int i = 0; i < level; i++) {
            if (currentElement == null) {
                return null;
            }
            currentElement = getPreviousElement(currentElement, elementMap);
        }
        return currentElement;
    }

    /**
     * 通用 获取所有mxCell元素列表
     */
    public List<Element> getMxCellElements(String diagramContent) {
        try (InputStream inputStream = new ByteArrayInputStream(diagramContent.getBytes(StandardCharsets.UTF_8))) {
            SAXBuilder saxBuilder = new SAXBuilder();
            Document document = saxBuilder.build(inputStream);
            // 核心节点
            Element rootElement = document.getRootElement();
            Element mxGraphModelElement = rootElement;
            if (mxGraphModelElement != null) {
                Element rootCellElement = mxGraphModelElement.getChild("root");
                if (rootCellElement != null) {
                    // 遍历<mxCell>
                    return rootCellElement.getChildren("mxCell");
                }
            }
        } catch (Exception e) {
            return null;
        }
        return new ArrayList<>();
    }

    /**
     * 通用 获取所有mxCell元素的elementMap
     */
    public Map<String, Element>  getelementMap(String diagramContent) {
        Map<String, Element> elementMap = new HashMap<>();
        try (InputStream inputStream = new ByteArrayInputStream(diagramContent.getBytes(StandardCharsets.UTF_8))) {
            SAXBuilder saxBuilder = new SAXBuilder();
            Document document = saxBuilder.build(inputStream);
            // 核心节点
            Element mxGraphModelElement = document.getRootElement();
            if (mxGraphModelElement != null) {
                Element rootCellElement = mxGraphModelElement.getChild("root");
                if (rootCellElement != null) {
                    // 遍历<mxCell>
                    List<Element> mxCell = rootCellElement.getChildren("mxCell");
                    mxCell.forEach(ce->{
                        elementMap.put(ce.getAttributeValue("id"),ce);
                    });
                    return elementMap;
                }
            }
        } catch (Exception e) {
            return null;
        }
        return elementMap;
    }

    public Integer parseIntSafe(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * 通用 获取元素连接的上一个元素
     */
    public Element getPreviousElement(Element element, Map<String, Element> elementMap) {
        String elementId = element.getAttributeValue("id");
        // 遍历所有元素查找连接到当前元素的边
        for (Element edge : elementMap.values()) {
            if ("1".equals(edge.getAttributeValue("edge"))) {
                String targetId = edge.getAttributeValue("target");
                // 如果当前元素是目标元素
                if (elementId != null && elementId.equals(targetId)) {
                    // 获取源元素ID
                    String sourceId = edge.getAttributeValue("source");
                    if (sourceId != null) {
                        // 返回源元素
                        return elementMap.get(sourceId);
                    }
                }
            }
        }
        return null;
    }

    /**
     * 通用 获取所有确认系统用例Element
     */
    public List<Element> getDerivativeSystemUseCase(String diagramContent,String belong){
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return null;
        }
        List<Element> derivativeMergeUseCaseList = new ArrayList<>();
        List<Element> derivativeSystemUseCaseList = new ArrayList<>(getMergeUseCaseElements(mxCellList, derivativeMergeUseCaseList));
        List<Element> exclusionUseCaseList = getExclusionUseCaseElements(mxCellList);
        for (Element mxCell : mxCellList) {
            // type属性
            String cellType = mxCell.getAttributeValue("type");
            String cellBelong = mxCell.getAttributeValue("belong");
            if ("derivative_system_use_case".equals(cellType)&&belong.equals(cellBelong)) {
                if (!exclusionUseCaseList.contains(mxCell) && !derivativeMergeUseCaseList.contains(mxCell)) {
                    derivativeSystemUseCaseList.add(mxCell);
                }
            }
        }
        return derivativeSystemUseCaseList;
    }

    /**
     * 通用 获取所有确认系统用例Element
     */
    public List<Element> getDerivativeSystemUseCase(String diagramContent){
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return null;
        }
        List<Element> derivativeMergeUseCaseList = new ArrayList<>();
        List<Element> derivativeSystemUseCaseList = new ArrayList<>(getMergeUseCaseElements(mxCellList, derivativeMergeUseCaseList));
        List<Element> exclusionUseCaseList = getExclusionUseCaseElements(mxCellList);
        for (Element mxCell : mxCellList) {
            // type属性
            String cellType = mxCell.getAttributeValue("type");
            String Class1 = mxCell.getAttributeValue("class");
            // 如果为排除项 跳过
            if (Class1!=null && Class1.equals("exclusion")) continue;
            if ("derivative_system_use_case".equals(cellType)) {
                if (!exclusionUseCaseList.contains(mxCell) && !derivativeMergeUseCaseList.contains(mxCell)) {
                    derivativeSystemUseCaseList.add(mxCell);
                }
            }
        }
        return derivativeSystemUseCaseList;
    }

    /**
     * 获取合并用例元素
     * @param mxCellList 用例图元素集合
     * @param derivativeMergeUseCaseList 确认合并用例列表
     * @return 合并用例列表
     */
    private List<Element> getMergeUseCaseElements(List<Element> mxCellList, List<Element> derivativeMergeUseCaseList) {
        // 获取所有合并连接线
        List<Element> mxMergeLineCellElementList = new ArrayList<>();
        // 获取所有合并线的目标id
        List<String> mxMergeLineTargetIdList = new ArrayList<>();
        for (Element mxCell : mxCellList) {
            String cellEdge = mxCell.getAttributeValue("edge");
            if (cellEdge != null && cellEdge.equals("1")) {
                String lineText = mxCell.getAttributeValue("value");
                if (lineText != null && lineText.equals(DrawioConstants.EDGE_MERGE)) {
                    mxMergeLineCellElementList.add(mxCell);
                    String targetId = mxCell.getAttributeValue("target");
                    if (targetId != null)
                        mxMergeLineTargetIdList.add(targetId);
                }
            }
        }
        // 获取所有合并用例
        List<Element> mxMergeUseCaseElementList = new ArrayList<>();
        mxMergeLineTargetIdList = mxMergeLineTargetIdList.stream().distinct().collect(Collectors.toList());
        for (String targetId : mxMergeLineTargetIdList) {
            for (Element mxCell : mxCellList) {
                String mxCellId = mxCell.getAttributeValue("id");
                if (mxCellId != null && mxCellId.equals(targetId)) {
                    mxMergeUseCaseElementList.add(mxCell);
                }
            }
        }
        // 获取所有合并原用例
        for (Element mxMergeLineCell : mxMergeLineCellElementList) {
            String sourceId = mxMergeLineCell.getAttributeValue("source");
            String targetId = mxMergeLineCell.getAttributeValue("target");
            for (Element mxCell : mxCellList) {
                String mxCellId = mxCell.getAttributeValue("id");
                if (mxCellId != null && (mxCellId.equals(targetId) || mxCellId.equals(sourceId))) {
                    if (!derivativeMergeUseCaseList.contains(mxCell)) {
                        derivativeMergeUseCaseList.add(mxCell);
                    }
                }
            }
        }
        return mxMergeUseCaseElementList;
    }

    /**
     * 获取排除用例元素
     * @param mxCellList 用例图元素集合
     * @return 排除用例列表
     */
    private List<Element> getExclusionUseCaseElements(List<Element> mxCellList) {
        // 获取排除连接线
        List<Element> mxExclusionLineCellElementList = new ArrayList<>();
        for (Element mxCell : mxCellList) {
            String cellEdge = mxCell.getAttributeValue("edge");
            if (cellEdge != null && cellEdge.equals("1")) {
                String lineText = mxCell.getAttributeValue("value");
                if (lineText != null && lineText.equals(DrawioConstants.EDGE_EXCLUSION)) {
                    mxExclusionLineCellElementList.add(mxCell);
                }
            }
        }
        // 获取所有排除用例
        List<Element> mxExclusionUseCaseElementList = new ArrayList<>();
        for (Element mxExclusionLineCell : mxExclusionLineCellElementList) {
            String sourceId = mxExclusionLineCell.getAttributeValue("source");
            String targetId = mxExclusionLineCell.getAttributeValue("target");
            for (Element mxCell : mxCellList) {
                String mxCellId = mxCell.getAttributeValue("id");
                if (mxCellId != null && (mxCellId.equals(targetId) || mxCellId.equals(sourceId))) {
                    mxExclusionUseCaseElementList.add(mxCell);
                }
            }
        }
        return mxExclusionUseCaseElementList;
    }

    public String getInteractiveDescriptBySITD(String diagramContent){
        List<Element> mxCellList = getMxCellElements(diagramContent);
        StringBuilder interactiveDescript = new StringBuilder();
        if (mxCellList == null) {
            return interactiveDescript.toString();
        }
        HashMap<Integer, String> stepMaps = new HashMap<Integer, String>();
        for (Element mxCell : mxCellList) { // 获取消息步骤序号标识
            String cellProp = mxCell.getAttributeValue("style");
            if (cellProp != null && cellProp.compareTo("ellipse;aspect=fixed;fillColor=#000000;align=center;fontColor=#FFFFFF;") == 0) {
                stepMaps.put(Integer.parseInt(mxCell.getAttributeValue("value")), mxCell.getAttributeValue("parent"));
            }
        }
        for (Integer key : stepMaps.keySet()) {
            for (Element stepCell : mxCellList) { // 获取时序消息
                String stepCellIdProp = stepCell.getAttributeValue("id");
                if (stepCellIdProp != null && stepCellIdProp.equals(stepMaps.get(key))) {
                    String edgeProp = stepCell.getAttributeValue("edge");
                    String parentProp = stepCell.getAttributeValue("parent");
                    // 判断 edge为1、parent为1 的是消息
                    if (edgeProp != null && parentProp != null && edgeProp.equals("1") && parentProp.equals("1")) {
                        String sourceProp = stepCell.getAttributeValue("source");
                        String valueProp = stepCell.getAttributeValue("value");
                        for (Element stepValueCell : mxCellList) { // 获取 消息发送者
                            String stepValueId = stepValueCell.getAttributeValue("id");
                            if (stepValueId != null && stepValueId.equals(sourceProp)) {
                                String value = stepValueCell.getAttributeValue("value");
                                interactiveDescript.append(String.format("%d.%s%s", key, value, valueProp));
                                break;
                            }
                        }
                        break;
                    }
                }
            }
        }
        return interactiveDescript.toString();
    }

    public List<String>  getInteractiveEntitysBySITD(String diagramContent){
        List<Element> mxCellList = getMxCellElements(diagramContent);
        List<String> resultList = new ArrayList<String>();
        for (Element mxCell : mxCellList) { // 获取消息步骤序号标识
            String cellProp = mxCell.getAttributeValue("style");
            if (cellProp != null && cellProp.startsWith("shape=umlLifeline;perimeter=lifelinePerimeter;")) {
                String cellValueProp = mxCell.getAttributeValue("value");
                if (cellValueProp.endsWith("-实体")) {
                    String entityName = cellValueProp.substring(0, cellValueProp.length() - "-实体".length());
                    resultList.add(entityName);
                }
            }
        }
        return resultList;
    }

    public List<String>  getObjectsOfDataFlowDiagramByModuleName(String diagramContent, String moduleName){
        List<String> resultList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        // 获取功能模块Cell
        String moduleId = "";
        if (mxCellList == null) {
            return resultList;
        }
        for (Element mxCell : mxCellList) {
            String cellStyle = mxCell.getAttributeValue("style");
            if (cellStyle != null && cellStyle.equals("html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.start")) {
                String cellName = mxCell.getAttributeValue("value");
                if (cellName != null && cellName.equals(moduleName)) {
                    moduleId = mxCell.getAttributeValue("id");
                    break;
                }
            }
        }
        List<Element> mxCellList2 = new ArrayList<>();
        List<String> connectLineIds = new ArrayList<>();
        // 获取其关联的Cell连接线
        for (Element mxCell : mxCellList) {
            String cellEdge = mxCell.getAttributeValue("edge");
            if (cellEdge != null && cellEdge.equals("1")) {
                connectLineIds.add(mxCell.getAttributeValue("id"));
                String target = mxCell.getAttributeValue("target");
                String source = mxCell.getAttributeValue("source");
                if ((target != null && target.equals(moduleId))
                        || (source != null && source.equals(moduleId))) {
                    mxCellList2.add(mxCell);
                }
            }
        }
        // 获取其关联的Cell
        // 筛选出数据表对象实体
        String dataStoreEntityStyle1 = "html=1;dashed=0;whiteSpace=wrap;shape=partialRectangle;right=0;";
        String dataStoreEntityStyle2 = "html=1;dashed=0;whiteSpace=wrap;shape=partialRectangle;right=0;left=0;";
        String dataStoreEntityStyle3 = "shape=cylinder;whiteSpace=wrap;html=1;boundedLbl=1;backgroundOutline=1;";
        String dataStoreEntityStyle4 = "html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.dataStoreID;align=left;spacingLeft=3;points=[[0,0],[0.5,0],[1,0],[0,0.5],[1,0.5],[0,1],[0.5,1],[1,1]];";
        for (Element mxCell : mxCellList2) {
            String target = mxCell.getAttributeValue("target");
            String source = mxCell.getAttributeValue("source");
            for (Element mxCell2 : mxCellList) {
                String cellid = mxCell2.getAttributeValue("id");
                if (cellid.equals(target) || cellid.equals(source)) {
                    String cellStyle = mxCell2.getAttributeValue("style");
                    if (cellStyle.contentEquals(dataStoreEntityStyle1) || cellStyle.contentEquals(dataStoreEntityStyle2)
                            || cellStyle.contentEquals(dataStoreEntityStyle3) || cellStyle.contentEquals(dataStoreEntityStyle4)) {
                        resultList.add(mxCell2.getAttributeValue("value"));
                    }
                }
            }
        }
        // 获取连接线上的实体
        for (String connectLineId : connectLineIds) {
            for (Element mxCell : mxCellList) {
                String cellParentId = mxCell.getAttributeValue("parent");
                if (cellParentId != null && cellParentId.equals(connectLineId)) {
                    String cellValue = mxCell.getAttributeValue("value");
                    for (Element mxCell2 : mxCellList2) { // 与处理进程相连的连接线
                        String cellLineId = mxCell2.getAttributeValue("id");
                        if (cellLineId.equals(connectLineId) && cellValue != null) {
                            // 匹配以，,、分割或无分割的实体
                            String regex = "([^，,、]+)";
                            Pattern pattern = Pattern.compile(regex);
                            Matcher matcher = pattern.matcher(cellValue);
                            while (matcher.find()) {
                                resultList.add(matcher.group());
                            }
                        }
                    }
                }
            }
        }
        return resultList;
    }

    /**
     * 返回数据流图中的存储实体
     * @param diagramContent 数据流图XML字符串
     * @return 实体名列表
     */
    public List<String>  getObjectsOfDataFlowDiagram(String diagramContent) {
        List<String> resultList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return resultList;
        }
        String dataStoreEntityStyle1 = "html=1;dashed=0;whiteSpace=wrap;shape=partialRectangle;right=0;";
        String dataStoreEntityStyle2 = "html=1;dashed=0;whiteSpace=wrap;shape=partialRectangle;right=0;left=0;";
        String dataStoreEntityStyle3 = "shape=cylinder;whiteSpace=wrap;html=1;boundedLbl=1;backgroundOutline=1;";
        String dataStoreEntityStyle4 = "html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.dataStoreID;align=left;spacingLeft=3;points=[[0,0],[0.5,0],[1,0],[0,0.5],[1,0.5],[0,1],[0.5,1],[1,1]];";
        // 筛选出数据表对象实体
        for (Element mxCell2 : mxCellList) {
            String cellStyle = mxCell2.getAttributeValue("style");
            if (cellStyle != null
            && (cellStyle.contentEquals(dataStoreEntityStyle1) || cellStyle.contentEquals(dataStoreEntityStyle2)
            || cellStyle.contentEquals(dataStoreEntityStyle3) || cellStyle.contentEquals(dataStoreEntityStyle4))) {
                resultList.add(mxCell2.getAttributeValue("value"));
            }
        }
        // 获取连接线上的实体
        List<String> connectLineIds = new ArrayList<>();
        // 获取其关联的Cell连接线
        for (Element mxCell : mxCellList) {
            String cellEdge = mxCell.getAttributeValue("edge");
            if (cellEdge != null && cellEdge.equals("1")) {
                connectLineIds.add(mxCell.getAttributeValue("id"));
            }
        }
        for (String connectLineId : connectLineIds) {
            for (Element mxCell : mxCellList) {
                String cellParentId = mxCell.getAttributeValue("parent");
                if (cellParentId != null && cellParentId.equals(connectLineId)) {
                    String cellValue = mxCell.getAttributeValue("value");
                    if (cellValue != null) {
                        // 匹配以，,、分割或无分割的实体
                        String regex = "([^，,、]+)";
                        Pattern pattern = Pattern.compile(regex);
                        Matcher matcher = pattern.matcher(cellValue);
                        while(matcher.find()) {
                            resultList.add(matcher.group());
                        }
                    }
                }
            }
        }
        return resultList;
    }

    public List<String>  getObjectsOfSitDiagram(String diagramContent) {
        List<String> resultList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return resultList;
        }
        String lifelineStyle = "shape=umlLifeline;perimeter=lifelinePerimeter;";
        // 筛选出数据表对象实体
        for (Element mxCell2 : mxCellList) {
            String cellStyle = mxCell2.getAttributeValue("style");
            if (cellStyle != null && cellStyle.startsWith(lifelineStyle)) {
                String value = mxCell2.getAttributeValue("value");
                if (value != null && value.endsWith("-实体")) {
                    int lastIndex = value.lastIndexOf("-实体");
                    if (lastIndex != -1) {
                        value = value.substring(0, lastIndex);
                    }
                    resultList.add(value);
                }
            }
        }
        return resultList;
    }

    public String getWorkFlowDiagramJson(String diagramContentXML) throws JsonProcessingException {
        // json {edges:[],nodes:[]}
        Map<String, Object> resultMap = new HashMap<>();
        List<Element> mxCellList = getMxCellElements(diagramContentXML);
        String nodeStyle = "rounded=1;whiteSpace=wrap;html=1;";
        String mxCellType = "SwimmingLaneElement";
        String startNodeStyle = "shape=ellipse;html=1;fillColor=strokeColor;strokeWidth=2;verticalLabelPosition=bottom;verticalAlignment=top;perimeter=ellipsePerimeter;";
        String endNodeStyle = "html=1;shape=mxgraph.sysml.actFinal;strokeWidth=2;verticalLabelPosition=bottom;verticalAlignment=top;";
        String finalNodeStyle2 = "html=1;shape=mxgraph.sysml.flowFinal;strokeWidth=2;verticalLabelPosition=bottom;verticalAlignment=top;";
        String mergeNodeStyle = "shape=rhombus;html=1;verticalLabelPosition=top;verticalAlignment=bottom;";
        String decisionNodeStyle = "shape=rhombus;html=1;verticalLabelPosition=bottom;verticalAlignment=top;";
        // 识别节点 node {code="",name=""}
        List<Object> nodeList = new ArrayList<>();
        for (Element mxCell : mxCellList) {
            String cellStyle = mxCell.getAttributeValue("style");
            String cellType = mxCell.getAttributeValue("type");
            boolean isMatch = false;
            if (cellStyle != null && cellStyle.contentEquals(nodeStyle) && cellType != null && cellType.contentEquals(mxCellType)) {
                // 普通节点
                isMatch = true;
            }
            else if (cellStyle != null && cellStyle.equals(startNodeStyle)) {
                // 初始节点
                isMatch = true;
            }
            else if (cellStyle != null && (cellStyle.equals(endNodeStyle) || cellStyle.equals(finalNodeStyle2))) {
                // 结束节点
                isMatch = true;
            }
            else if (cellStyle != null && (cellStyle.equals(mergeNodeStyle) || cellStyle.equals(decisionNodeStyle))) {
                // if...else 节点和merge节点
                isMatch = true;
            }
            if (isMatch) {
                Map<String, Object> mxCellMap = new HashMap<>();
                mxCellMap.put("code", mxCell.getAttributeValue("id"));
                mxCellMap.put("name", mxCell.getAttributeValue("value"));
                nodeList.add(mxCellMap);
            }
        }
        resultMap.put("nodes", nodeList);
        // 识别边 edge {code="", target="", source=""}
        List<Object> edgeList = new ArrayList<>();
        String edgeStartWithStyle = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;";
        String edgeStartWithStyle1 = "edgeStyle=elbowEdgeStyle;html=1;elbow=";
        for (Element mxCell : mxCellList) {
            Map<String, Object> mxCellMap = new HashMap<>();
            String cellStyle = mxCell.getAttributeValue("style");
            String edgeMark = mxCell.getAttributeValue("edge");
            if (edgeMark != null && edgeMark.equals("1")) {
                if (cellStyle != null && cellStyle.startsWith(edgeStartWithStyle)) {
                    mxCellMap.put("code", mxCell.getAttributeValue("id"));
                    mxCellMap.put("name", "");
                    mxCellMap.put("target", mxCell.getAttributeValue("target"));
                    mxCellMap.put("source", mxCell.getAttributeValue("source"));
                }
                else if (cellStyle != null && cellStyle.startsWith(edgeStartWithStyle1)) {
                    mxCellMap.put("code", mxCell.getAttributeValue("id"));
                    mxCellMap.put("name", mxCell.getAttributeValue("value"));
                    mxCellMap.put("target", mxCell.getAttributeValue("target"));
                    mxCellMap.put("source", mxCell.getAttributeValue("source"));
                }
            }
            if (!mxCellMap.isEmpty()) {
                edgeList.add(mxCellMap);
            }
        }
        resultMap.put("edges", edgeList);
        return objectMapper.writeValueAsString(resultMap);
    }

    /**
     * 获取连接到指定图元的所有连线元素
     */
    public List<Element> getConnectedEdges(Element element, String diagramContent) {
        String elementId = element.getAttributeValue("id");
        List<Element> connectedEdges = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return connectedEdges;
        }

        for (Element mxCell : mxCellList) {
            String edge = mxCell.getAttributeValue("edge");
            // 检查是否为边元素
            if ("1".equals(edge)) {
                String source = mxCell.getAttributeValue("source");
                String target = mxCell.getAttributeValue("target");
                // 如果边的源或目标是指定的图元ID，则添加到结果列表
                if (elementId.equals(source) || elementId.equals(target)) {
                    connectedEdges.add(mxCell);
                }
            }
        }

        return connectedEdges;
    }

    /**
     * 通用方法：解析派生系统用例（derivative_system_use_case），返回结构化对象列表
     * 示例XML格式：
     * <mxCell id="yEhjWA2ZyEfg6FfWo0pk-1" parent="1" style="ellipse;whiteSpace=wrap;html=1;" 
     *         type="derivative_system_use_case" value="重置" vertex="1" belong="actor">
     *     <mxGeometry as="geometry" height="80" width="120" x="640" y="90"/>
     * </mxCell>
     * 
     * @param diagramContent 用例图XML内容
     * @return 派生系统用例列表，每个用例包含id和name属性
     */
    public List<UseCase> parseDerivativeSystemUseCases(String diagramContent) {
        List<UseCase> useCaseList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return useCaseList;
        }
        
        // 获取需要排除的用例（合并用例和排除用例）
        List<Element> derivativeMergeUseCaseList = new ArrayList<>();
        getMergeUseCaseElements(mxCellList, derivativeMergeUseCaseList);
        List<Element> exclusionUseCaseList = getExclusionUseCaseElements(mxCellList);
        
        for (Element mxCell : mxCellList) {
            String cellType = mxCell.getAttributeValue("type");
            String cellClass = mxCell.getAttributeValue("class");
            
            // 跳过排除项
            if (cellClass != null && cellClass.equals("exclusion")) {
                continue;
            }
            
            // 检查是否为派生系统用例类型
            if ("derivative_system_use_case".equals(cellType)) {
                // 排除合并用例和排除用例
                if (!exclusionUseCaseList.contains(mxCell) && !derivativeMergeUseCaseList.contains(mxCell)) {
                    String id = mxCell.getAttributeValue("id");
                    String name = mxCell.getAttributeValue("value");
                    
                    UseCase useCase = new UseCase();
                    useCase.setId(id);
                    useCase.setName(name);
                    useCase.setType(cellType);
                    
                    // 可选：解析坐标和尺寸信息
                    Element geometryElement = mxCell.getChild("mxGeometry");
                    if (geometryElement != null) {
                        Integer x = parseIntSafe(geometryElement.getAttributeValue("x"));
                        Integer y = parseIntSafe(geometryElement.getAttributeValue("y"));
                        Integer width = parseIntSafe(geometryElement.getAttributeValue("width"));
                        Integer height = parseIntSafe(geometryElement.getAttributeValue("height"));
                        
                        if (x != null) useCase.setX(x);
                        if (y != null) useCase.setY(y);
                        if (width != null) useCase.setWidth(width);
                        if (height != null) useCase.setHeight(height);
                    }
                    
                    useCaseList.add(useCase);
                }
            }
        }
        
        return useCaseList;
    }

    /**
     * 通用方法：根据belong属性解析派生系统用例
     * 
     * @param diagramContent 用例图XML内容
     * @param belong belong属性值，用于筛选特定归属的用例（如"actor"）
     * @return 符合条件的派生系统用例列表
     */
    public List<UseCase> parseDerivativeSystemUseCasesByBelong(String diagramContent, String belong) {
        List<UseCase> useCaseList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return useCaseList;
        }
        
        // 获取需要排除的用例
        List<Element> derivativeMergeUseCaseList = new ArrayList<>();
        getMergeUseCaseElements(mxCellList, derivativeMergeUseCaseList);
        List<Element> exclusionUseCaseList = getExclusionUseCaseElements(mxCellList);
        
        for (Element mxCell : mxCellList) {
            String cellType = mxCell.getAttributeValue("type");
            String cellBelong = mxCell.getAttributeValue("belong");
            
            // 检查类型和belong属性
            if ("derivative_system_use_case".equals(cellType) && belong.equals(cellBelong)) {
                // 排除合并用例和排除用例
                if (!exclusionUseCaseList.contains(mxCell) && !derivativeMergeUseCaseList.contains(mxCell)) {
                    String id = mxCell.getAttributeValue("id");
                    String name = mxCell.getAttributeValue("value");
                    
                    UseCase useCase = new UseCase();
                    useCase.setId(id);
                    useCase.setName(name);
                    useCase.setType(cellType);
                    
                    // 可选：解析坐标和尺寸信息
                    Element geometryElement = mxCell.getChild("mxGeometry");
                    if (geometryElement != null) {
                        Integer x = parseIntSafe(geometryElement.getAttributeValue("x"));
                        Integer y = parseIntSafe(geometryElement.getAttributeValue("y"));
                        Integer width = parseIntSafe(geometryElement.getAttributeValue("width"));
                        Integer height = parseIntSafe(geometryElement.getAttributeValue("height"));
                        
                        if (x != null) useCase.setX(x);
                        if (y != null) useCase.setY(y);
                        if (width != null) useCase.setWidth(width);
                        if (height != null) useCase.setHeight(height);
                    }
                    
                    useCaseList.add(useCase);
                }
            }
        }
        
        return useCaseList;
    }
}
