package com.sunsheen.mom.design.uml;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.InputSource;

/**
 * 解析mxGraph模型XML并转换为Java对象
 */
public class MxGraphParser {
    
    /**
     *_mxCell_ 对象表示图中的一个单元格（节点或边）
     */
    public static class MxCell {
        private String id;
        private String parentId;
        private String value;
        private String style;
        private boolean isVertex;
        private boolean isEdge;
        private MxGeometry geometry;
        private String source;
        private String target;
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getParentId() { return parentId; }
        public void setParentId(String parentId) { this.parentId = parentId; }
        
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        
        public String getStyle() { return style; }
        public void setStyle(String style) { this.style = style; }
        
        public boolean isVertex() { return isVertex; }
        public void setVertex(boolean vertex) { isVertex = vertex; }
        
        public boolean isEdge() { return isEdge; }
        public void setEdge(boolean edge) { isEdge = edge; }
        
        public MxGeometry getGeometry() { return geometry; }
        public void setGeometry(MxGeometry geometry) { this.geometry = geometry; }
        
        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }
        
        public String getTarget() { return target; }
        public void setTarget(String target) { this.target = target; }
    }
    
    /**
     * _mxGeometry_ 对象表示单元格的几何信息
     */
    public static class MxGeometry {
        private double x;
        private double y;
        private double width;
        private double height;
        private List<double[]> points;
        
        // Getters and setters
        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        
        public double getY() { return y; }
        public void setY(double y) { this.y = y; }
        
        public double getWidth() { return width; }
        public void setWidth(double width) { this.width = width; }
        
        public double getHeight() { return height; }
        public void setHeight(double height) { this.height = height; }
        
        public List<double[]> getPoints() { return points; }
        public void setPoints(List<double[]> points) { this.points = points; }
    }
    
    /**
     * 解析mxGraph XML内容并返回_mxCell_ 列表
     * @param xmlContent XML字符串内容
     * @return _mxCell_ 对象列表
     */
    public static List<MxCell> parseMxGraphXml(String xmlContent) {
        List<MxCell> cells = new ArrayList<>();
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xmlContent)));
            
            // 获取根元素
            Element rootElement = document.getDocumentElement();
            NodeList cellNodes = rootElement.getElementsByTagName("mxCell");
            
            for (int i = 0; i < cellNodes.getLength(); i++) {
                Element cellElement = (Element) cellNodes.item(i);
                MxCell cell = new MxCell();
                
                // 解析基本属性
                cell.setId(cellElement.getAttribute("id"));
                cell.setParentId(cellElement.getAttribute("parent"));
                cell.setValue(cellElement.getAttribute("value"));
                cell.setStyle(cellElement.getAttribute("style"));
                
                // 判断是顶点还是边
                String vertexAttr = cellElement.getAttribute("vertex");
                String edgeAttr = cellElement.getAttribute("edge");
                cell.setVertex("1".equals(vertexAttr));
                cell.setEdge("1".equals(edgeAttr));
                
                // 解析source和target（针对边）
                if (cellElement.hasAttribute("source")) {
                    cell.setSource(cellElement.getAttribute("source"));
                }
                if (cellElement.hasAttribute("target")) {
                    cell.setTarget(cellElement.getAttribute("target"));
                }
                
                // 解析几何信息
                NodeList geometryNodes = cellElement.getElementsByTagName("mxGeometry");
                if (geometryNodes.getLength() > 0) {
                    Element geometryElement = (Element) geometryNodes.item(0);
                    MxGeometry geometry = new MxGeometry();
                    
                    // 解析坐标和尺寸
                    if (geometryElement.hasAttribute("x")) {
                        geometry.setX(Double.parseDouble(geometryElement.getAttribute("x")));
                    }
                    if (geometryElement.hasAttribute("y")) {
                        geometry.setY(Double.parseDouble(geometryElement.getAttribute("y")));
                    }
                    if (geometryElement.hasAttribute("width")) {
                        geometry.setWidth(Double.parseDouble(geometryElement.getAttribute("width")));
                    }
                    if (geometryElement.hasAttribute("height")) {
                        geometry.setHeight(Double.parseDouble(geometryElement.getAttribute("height")));
                    }
                    
                    // 解析点数组（如边的控制点）
                    NodeList arrayNodes = geometryElement.getElementsByTagName("Array");
                    if (arrayNodes.getLength() > 0) {
                        List<double[]> points = new ArrayList<>();
                        NodeList pointNodes = ((Element) arrayNodes.item(0)).getElementsByTagName("mxPoint");
                        for (int j = 0; j < pointNodes.getLength(); j++) {
                            Element pointElement = (Element) pointNodes.item(j);
                            double x = 0, y = 0;
                            if (pointElement.hasAttribute("x")) {
                                x = Double.parseDouble(pointElement.getAttribute("x"));
                            }
                            if (pointElement.hasAttribute("y")) {
                                y = Double.parseDouble(pointElement.getAttribute("y"));
                            }
                            points.add(new double[]{x, y});
                        }
                        geometry.setPoints(points);
                    }
                    
                    cell.setGeometry(geometry);
                }
                
                cells.add(cell);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return cells;
    }
}
