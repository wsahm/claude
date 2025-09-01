package com.sunsheen.mom.design.buider;

import com.sunsheen.mom.design.pojo.entity.drawio.DrawioDocument;

public interface DrawioBuilder {
    // 添加角色
    DrawioBuilder addActor(String id, String name, int x, int y);
    // 添加角色，带自定义样式
    DrawioBuilder addActor(String id, String name, int x, int y, String style);
    // 添加用例
    DrawioBuilder addUseCase(String id, String name, int x, int y);
    // 添加用例，带自定义样式
    DrawioBuilder addUseCase(String id, String name, int x, int y, String style);
    // 添加连接
    DrawioBuilder addConnection(String id, String sourceId, String targetId);
    // 添加连接，带目标点
    DrawioBuilder addConnection(String id, String sourceId, String targetId, int targetPointX, int targetPointY);
    // 添加连接，带自定义样式
    DrawioBuilder addConnection(String id, String sourceId, String targetId, String style);
    // 构建文档对象
    DrawioBuilder build();
    // 使用默认模板生成XML
    String generateXml();
    // 使用指定模板生成XML
    String generateXml(String templateName);
}
