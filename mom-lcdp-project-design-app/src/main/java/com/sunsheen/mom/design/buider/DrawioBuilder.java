package com.sunsheen.mom.design.buider;

public interface DrawioBuilder {
    // 添加角色
    DrawioBuilder addActor(String id, String name, int x, int y);
    // 添加角色，带自定义样式
    DrawioBuilder addActor(String id, String name, int x, int y, String style);
    // 添加用例
    DrawioBuilder addUseCase(String id, String name, int x, int y,String type);
    // 添加用例，带自定义样式
    DrawioBuilder addUseCase(String id, String name, int x, int y, String type,String style);

    DrawioBuilder addUseCase(String id, String name, int x, int y, int width, int height, String type, String style);

    // 添加连接
    DrawioBuilder addConnection(String id, String sourceId, String targetId);
    // 添加连接，带值
    DrawioBuilder addConnectionWithValue(String id, String sourceId, String targetId,String value);
    // 添加连接，带自定义样式
    DrawioBuilder addConnection(String id, String sourceId, String targetId, String style);
    // 添加连接，带自定义样式，带targetPoint
    DrawioBuilder addConnection(String id, String sourceId, String targetId,Integer targetPointX,Integer targetPointY, String style);
    // 添加文字
    DrawioBuilder addText(String id,String value,String parent);
    // 添加泳道
    DrawioBuilder addSwimmingLane(String id, String name, int x, int y);
    // 添加泳道元素
    DrawioBuilder addSwimmingLaneElement(String id, String name, int x, int y);
    // 添加泳道标题
    DrawioBuilder addSwimmingLaneTitle(String id, String name, int x, int y,int width);
    // 添加矩形
    public DrawioBuilder addRectangle(String id, String name, int x1, int y1, int width, int height, boolean isRounded);
    // 构建文档对象
    DrawioBuilder build();
    // 使用默认模板生成XML
    String generateXml();
    // 使用指定模板生成XML
    String generateXml(String templateName);
}
