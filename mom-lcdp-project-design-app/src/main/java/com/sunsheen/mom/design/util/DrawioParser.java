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
import java.util.List;

@Component
public class DrawioParser {

    // 获取图中角色
    public List<Actor> getActors(String useCaseDiagramContent){
        List<Actor> actorList = new ArrayList<>();
        // 转为InputStream
        try (InputStream inputStream = new ByteArrayInputStream(useCaseDiagramContent.getBytes(StandardCharsets.UTF_8))) {
            SAXBuilder saxBuilder = new SAXBuilder();
            Document document = saxBuilder.build(inputStream);
            // 核心节点
            Element rootElement = document.getRootElement();
            Element mxGraphModelElement;
            Element rootCellElement;

            // 两种结构，带 diagram 标签、不带 diagram 标签
            if ("diagram".equals(rootElement.getName())) {
                mxGraphModelElement = rootElement.getChild("mxGraphModel");
            } else if ("mxGraphModel".equals(rootElement.getName())) {
                mxGraphModelElement = rootElement;
            } else {
                // 如果根元素不是 diagram 或 mxGraphModel，查找子元素
                Element diagramElement = rootElement.getChild("diagram");
                if (diagramElement != null) {
                    mxGraphModelElement = diagramElement.getChild("mxGraphModel");
                } else {
                    mxGraphModelElement = rootElement.getChild("mxGraphModel");
                }
            }

            if (mxGraphModelElement != null) {
                rootCellElement = mxGraphModelElement.getChild("root");
                if (rootCellElement != null) {
                    // 遍历<mxCell>
                    List<Element> mxCellList = rootCellElement.getChildren("mxCell");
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
//                                actor.setY(parseIntSafe(geometryElement.getAttributeValue("y")));
//                                actor.setWidth(parseIntSafe(geometryElement.getAttributeValue("width")));
//                                actor.setHeight(parseIntSafe(geometryElement.getAttributeValue("height")));
                            }
                            actorList.add(actor);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return actorList;
    }

    private Integer parseIntSafe(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
