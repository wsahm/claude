package com.sunsheen.mom.design.util;

import com.sunsheen.mom.design.pojo.entity.drawio.Actor;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DrawioParser {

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
        List<Element> derivativeSystemUseCaseList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return null;
        }
        for (Element mxCell : mxCellList) {
            // type属性
            String cellType = mxCell.getAttributeValue("type");
            String cellBelong = mxCell.getAttributeValue("belong");
            if ("derivative_system_use_case".equals(cellType)&&belong.equals(cellBelong)) {
                derivativeSystemUseCaseList.add(mxCell);
            }
        }
        return derivativeSystemUseCaseList;
    }
    public List<Element> getDerivativeSystemUseCase2(String diagramContent){
        List<Element> derivativeSystemUseCaseList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return null;
        }
        for (Element mxCell : mxCellList) {
            // type属性
            String cellType = mxCell.getAttributeValue("type");
            if ("derivative_system_use_case".equals(cellType)) {
                derivativeSystemUseCaseList.add(mxCell);
            }
        }
        return derivativeSystemUseCaseList;
    }
    /**
     * 通用 获取所有确认系统用例Element
     */
    public List<Element> getDerivativeSystemUseCase(String diagramContent){
        List<Element> derivativeSystemUseCaseList = new ArrayList<>();
        List<Element> mxCellList = getMxCellElements(diagramContent);
        if (mxCellList == null) {
            return null;
        }
        for (Element mxCell : mxCellList) {
            // type属性
            String cellType = mxCell.getAttributeValue("type");
            if ("derivative_system_use_case".equals(cellType)) {
                derivativeSystemUseCaseList.add(mxCell);
            }
        }
        return derivativeSystemUseCaseList;
    }


}
