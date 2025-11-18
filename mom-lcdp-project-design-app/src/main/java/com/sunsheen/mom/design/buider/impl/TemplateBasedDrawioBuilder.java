package com.sunsheen.mom.design.buider.impl;

import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.pojo.entity.drawio.*;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
@Component
public class TemplateBasedDrawioBuilder implements DrawioBuilder {
    private DrawioDocument document;
    private final freemarker.template.Configuration freemarkerConfig;

    @Autowired
    public TemplateBasedDrawioBuilder(freemarker.template.Configuration freemarkerConfig) {
        this.freemarkerConfig = freemarkerConfig;
        initializeDocument();
    }

    private void initializeDocument() {
        document = new DrawioDocument();
        document.setModified(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(new Date()));
        document.setEtag(UUID.randomUUID().toString().substring(0, 20));
        document.setDiagramId(UUID.randomUUID().toString().replace("-", ""));
    }

    @Override
    public DrawioBuilder addActor(String id, String name, int x, int y) {
        return addActor(id, name, x, y, "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;");
    }

    @Override
    public DrawioBuilder addActor(String id, String name, int x, int y, String style) {
        Actor actor = new Actor(id, name, x, y);
        actor.setStyle(style);
        document.addActor(actor);
        return this;
    }

    @Override
    public DrawioBuilder addUseCase(String id, String name, int x, int y,String type) {
        return addUseCase(id, name, x, y, type,"ellipse;whiteSpace=wrap;html=1;");
    }

    @Override
    public DrawioBuilder addUseCase(String id, String name, int x, int y,String type, String style) {
        UseCase useCase = new UseCase(id, name, x, y);
        useCase.setStyle(style);
        useCase.setType(type);
        document.addUseCase(useCase);
        return this;
    }

    @Override
    public DrawioBuilder addUseCase(String id, String name, int x, int y, int width, int height, String type, String style) {
        UseCase useCase = new UseCase(id, name, x, y,width,height,style,type);
        document.addUseCase(useCase);
        return this;
    }

    @Override
    public DrawioBuilder addConnection(String id, String sourceId, String targetId) {
        return addConnection(id, sourceId, targetId, "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;");
    }

    @Override
    public DrawioBuilder addConnectionWithValue(String id, String sourceId, String targetId, String value) {
        Connection connection = new Connection(id, sourceId, targetId);
        connection.setStyle("rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;");
        connection.setValue(value);
        document.addConnection(connection);
        return this;
    }

    @Override
    public DrawioBuilder addConnection(String id, String sourceId, String targetId, String style) {
        Connection connection = new Connection(id, sourceId, targetId);
        connection.setStyle(style);
        document.addConnection(connection);
        return this;
    }

    @Override
    public DrawioBuilder addRectangle(String id, String name, int x1, int y1, int width, int height, boolean isRounded) {
        Rectangle rectangle = new Rectangle(id, name, x1, y1, width, height, isRounded);
        document.addRectangle(rectangle);
        return this;
    }

    @Override
    public DrawioBuilder addConnection(String id, String sourceId, String targetId, Integer targetPointX, Integer targetPointY, String style) {
        Connection connection = new Connection(id, sourceId, targetId,null,targetPointX,targetPointY,style);
        document.addConnection(connection);
        return this;
    }

    @Override
    public DrawioBuilder addText(String id, String value, String parent) {
        Text text = new Text(id, value, parent);
        document.addText(text);
        return this;
    }

    @Override
    public DrawioBuilder addSwimmingLane(String id, String name, int x, int y) {
        SwimmingLane swimmingLane = new SwimmingLane(id, name, x, y);
        document.addSwimmingLane(swimmingLane);
        return this;
    }

    @Override
    public DrawioBuilder addSwimmingLaneElement(String id, String name, int x, int y) {
        SwimmingLaneElement swimmingLaneElement = new SwimmingLaneElement(id, name, x, y);
        document.addSwimmingLaneElement(swimmingLaneElement);
        return this;
    }

    @Override
    public DrawioBuilder addSwimmingLaneTitle(String id, String name, int x, int y, int width) {
        SwimmingLaneTitle swimmingLaneTitle = new SwimmingLaneTitle(id,name,x,y,width);
        document.addSwimmingLaneTitle(swimmingLaneTitle);
        return this;
    }

    @Override
    public DrawioBuilder build() {
        // 重置构建器以便创建新文档
        initializeDocument();
        return this;
    }

    @Override
    public String generateXml() {
        return generateXml("main.ftl");
    }

    @Override
    public String generateXml(String templateName) {
        try {    
            // 创建数据模型
            Map<String, Object> dataModel = new HashMap<>();
            dataModel.put("document", document);
            // 获取模板并处理
            Template template = freemarkerConfig.getTemplate(templateName);
            try (StringWriter writer = new StringWriter()) {
                template.process(dataModel, writer);
                return writer.toString();
            } catch (TemplateException e) {
                throw new RuntimeException(e);
            }
        } catch (IOException e) {
            throw new RuntimeException("生成XML失败", e);
        } finally {
            build();
        }
    }
}
