package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class FlowDataDto {
    private String original;
    private Flow flow;
}

@Data
class Flow {
    private List<Cell> cells;
}

@Data
class Cell {
    // 公共字段（所有 cell 都可能有）
    private Boolean visible;
    private Size size;
    private String shape;
    private CellData data;
    private Position position;
    private String id;
    private Attrs attrs;
    private Integer zIndex;

    // 节点特有字段
    private String view;
    private List<String> effect;
    private Ports ports;
    private Tools tools;

    // 边（edge）特有字段
    private EdgeEndpoint source;
    private EdgeEndpoint target;
}

@Data
class Size {
    private int width;
    private int height;
}

@Data
class Position {
    private int x;
    private int y;
}

@Data
class CellData {
    private ContextMenu contextMenu;
    private String name;           // start-node / task-node / end-node 有
    private String sceneCode;      // task-node 特有
}

@Data
class ContextMenu {
    private boolean open;
}

@Data
class Attrs {
    private TextAttr text;         // lane 使用
    private LineAttr line;         // edge 使用
}

@Data
class TextAttr {
    private String text;
}

@Data
class LineAttr {
    private int strokeWidth;
    private String stroke;
}

@Data
class EdgeEndpoint {
    private String port;
    private String cell;
}

@Data
class Ports {
    private Map<String, PortGroup> groups;
    private List<PortItem> items;
}

@Data
class PortGroup {
    private PortPosition position;
    private CircleAttrs attrs;
}

@Data
class PortPosition {
    private PositionArgs args;
}

@Data
class PositionArgs {
    private int x;
    private int y;
    private String name;
}

@Data
class CircleAttrs {
    private int r;
    private String fill;
    private boolean magnet;
    private String stroke;
}

@Data
class PortItem {
    private String id;
    private String group;
}

@Data
class Tools {
    private List<ToolItem> items;
}

@Data
class ToolItem {
    private ToolArgs args;
    private String name;
}

@Data
class ToolArgs {
    private int x;
    private int y;
    private ToolStyleAttrs attrs;
}

@Data
class ToolStyleAttrs {
    private String backgroundColor;
}
