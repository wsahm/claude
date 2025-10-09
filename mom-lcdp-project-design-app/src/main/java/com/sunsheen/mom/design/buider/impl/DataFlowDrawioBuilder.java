package com.sunsheen.mom.design.buider.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.pojo.entity.BusinessProcessDiagram;
import com.sunsheen.mom.design.repository.BusinessProcessDiagramRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class DataFlowDrawioBuilder {
    @Resource
    private DrawioBuilder drawioBuilder;
    @Resource
    private BusinessProcessDiagramRepository businessProcessDiagramRepository;

    // 样式常量定义
    private static final String PROCESS_STYLE = "rounded=1;whiteSpace=wrap;html=1;fillColor=#e1f5fe;strokeColor=#01579b;strokeWidth=2;";
    private static final String TERMINATOR_STYLE = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;fillColor=#f3e5f5;strokeColor=#4a148c;strokeWidth=2;";
    private static final String DATA_STORE_STYLE = "shape=document;whiteSpace=wrap;html=1;fillColor=#e8f5e8;strokeColor=#1b5e20;strokeWidth=2;";
    private static final String CONNECTION_STYLE = "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;entryX=0.5;entryY=0;entryDx=0;entryDy=0;exitX=0.5;exitY=1;exitDx=0;exitDy=0;";
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // 布局常量
    private static final int NODE_WIDTH = 120;
    private static final int NODE_HEIGHT = 60;
    private static final int HORIZONTAL_SPACING = 150;  // 水平间距
    private static final int VERTICAL_SPACING = 150;    // 垂直间距
    private static final int START_X = 150;             // 起始X坐标
    private static final int START_Y = 150;             // 起始Y坐标
    private static final int GROUP_SPACING = 300;       // 组之间的间距

    /**
     * 通用方法 根据提供的节点和边数据构建数据流图
     */
    public String buildDataFlowDiagram(Map<String, Object> graphData) {
        // 处理nodes和edges的数据结构
        List<Map<String, Object>> nodes = (List<Map<String, Object>>) graphData.get("nodes");
        List<Map<String, Object>> edges = (List<Map<String, Object>>) graphData.get("edges");

        DrawioBuilder builder = drawioBuilder.build();

        // 创建ID映射以确保唯一性
        Map<String, String> nodeIdMap = new ConcurrentHashMap<>();
        AtomicInteger nodeIdCounter = new AtomicInteger(0);
        
        // 添加所有节点
        addAllNodes(builder, nodes, edges, nodeIdMap, nodeIdCounter);

        // 添加所有连接
        addAllConnections(builder, edges, nodeIdMap, nodeIdCounter);

        return builder.generateXml();
    }

    /**
     * 构建您提供的特定数据流图
     */
    public String buildSpecificDataFlowDiagram() {
        // 这里使用您提供的原始数据
        BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findByFactoryId("101");
        String dataFlowDiagram = businessProcessDiagram.getDataFlowDiagram();
        Map<String, Object> graphData = null;
        try {
            graphData = objectMapper.readValue(dataFlowDiagram, Map.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        return buildDataFlowDiagram(graphData);
    }

    /**
     * 添加所有节点
     */
    private void addAllNodes(DrawioBuilder builder, List<Map<String, Object>> nodes, List<Map<String, Object>> edges, 
                            Map<String, String> nodeIdMap, AtomicInteger nodeIdCounter) {
        // 分组节点：以ProcessModel为中心，关联TerminatorModel和DataStoreModel
        List<Map<String, Object>> processNodes = new ArrayList<>();
        List<Map<String, Object>> terminatorNodes = new ArrayList<>();
        List<Map<String, Object>> dataStoreNodes = new ArrayList<>();
        List<Map<String, Object>> otherNodes = new ArrayList<>();
        
        // 分类节点
        for (Map<String, Object> node : nodes) {
            String type = (String) node.get("type");
            switch (type) {
                case "ProcessModel":
                    processNodes.add(node);
                    break;
                case "TerminatorModel":
                    terminatorNodes.add(node);
                    break;
                case "DataStoreModel":
                    dataStoreNodes.add(node);
                    break;
                default:
                    otherNodes.add(node);
                    break;
            }
        }
        
        // 为每个ProcessModel创建一个组，并放置相关节点
        int groupIndex = 0;
        for (Map<String, Object> processNode : processNodes) {
            // 计算组的起始位置
            int groupStartX = START_X + groupIndex * GROUP_SPACING;
            int groupStartY = START_Y;
            
            // 放置ProcessModel节点（在组的中心）
            int processX = groupStartX;
            int processY = groupStartY;
            
            String processCode = (String) processNode.get("code");
            String processName = (String) processNode.get("name");
            
            // 获取原始坐标信息（如果存在）
            Integer originalX = (Integer) processNode.get("x");
            Integer originalY = (Integer) processNode.get("y");
            
            // 如果原始坐标存在且有效，使用原始坐标
            if (originalX != null && originalY != null && originalX > 0 && originalY > 0) {
                processX = originalX;
                processY = originalY;
            }
            
            // 生成唯一ID
            String processUniqueId = generateUniqueNodeId(processCode, nodeIdMap, nodeIdCounter);
            
            Integer width = (Integer) processNode.get("width");
            Integer height = (Integer) processNode.get("height");
            
            if (width == null) width = NODE_WIDTH;
            if (height == null) height = NODE_HEIGHT;
            
            builder.addUseCase(processUniqueId, processName, processX, processY, "ProcessModel", PROCESS_STYLE);
            nodeIdMap.put(processCode, processUniqueId);
            
            // 查找与当前ProcessModel连接的TerminatorModel和DataStoreModel节点
            List<Map<String, Object>> connectedTerminators = new ArrayList<>();
            List<Map<String, Object>> connectedDataStores = new ArrayList<>();
            
            for (Map<String, Object> edge : edges) {
                String source = (String) edge.get("source");
                String target = (String) edge.get("target");
                
                // 检查连接关系
                if (source.equals(processCode) || target.equals(processCode)) {
                    // 查找连接的TerminatorModel节点
                    for (Map<String, Object> terminatorNode : terminatorNodes) {
                        String terminatorCode = (String) terminatorNode.get("code");
                        if ((source.equals(terminatorCode) && target.equals(processCode)) ||
                            (target.equals(terminatorCode) && source.equals(processCode))) {
                            if (!connectedTerminators.contains(terminatorNode)) {
                                connectedTerminators.add(terminatorNode);
                            }
                        }
                    }
                    
                    // 查找连接的DataStoreModel节点
                    for (Map<String, Object> dataStoreNode : dataStoreNodes) {
                        String dataStoreCode = (String) dataStoreNode.get("code");
                        if ((source.equals(dataStoreCode) && target.equals(processCode)) ||
                            (target.equals(dataStoreCode) && source.equals(processCode))) {
                            if (!connectedDataStores.contains(dataStoreNode)) {
                                connectedDataStores.add(dataStoreNode);
                            }
                        }
                    }
                }
            }
            
            // 放置连接的TerminatorModel节点（放在ProcessModel上方）
            int terminatorStartX = processX - (connectedTerminators.size() * (NODE_WIDTH + HORIZONTAL_SPACING)) / 2;
            for (int i = 0; i < connectedTerminators.size(); i++) {
                Map<String, Object> terminatorNode = connectedTerminators.get(i);
                String terminatorCode = (String) terminatorNode.get("code");
                String terminatorName = (String) terminatorNode.get("name");
                
                int terminatorX = terminatorStartX + i * (NODE_WIDTH + HORIZONTAL_SPACING);
                int terminatorY = processY - VERTICAL_SPACING;
                
                // 获取原始坐标信息（如果存在）
                Integer origX = (Integer) terminatorNode.get("x");
                Integer origY = (Integer) terminatorNode.get("y");
                
                // 如果原始坐标存在且有效，使用原始坐标
                if (origX != null && origY != null && origX > 0 && origY > 0) {
                    terminatorX = origX;
                    terminatorY = origY;
                }
                
                // 生成唯一ID
                String terminatorUniqueId = generateUniqueNodeId(terminatorCode, nodeIdMap, nodeIdCounter);
                
                width = (Integer) terminatorNode.get("width");
                height = (Integer) terminatorNode.get("height");
                
                if (width == null) width = NODE_WIDTH;
                if (height == null) height = NODE_HEIGHT;
                
                builder.addActor(terminatorUniqueId, terminatorName, terminatorX, terminatorY, TERMINATOR_STYLE);
                nodeIdMap.put(terminatorCode, terminatorUniqueId);
            }
            
            // 放置连接的DataStoreModel节点（放在ProcessModel下方）
            int dataStoreStartX = processX - (connectedDataStores.size() * (NODE_WIDTH + HORIZONTAL_SPACING)) / 2;
            for (int i = 0; i < connectedDataStores.size(); i++) {
                Map<String, Object> dataStoreNode = connectedDataStores.get(i);
                String dataStoreCode = (String) dataStoreNode.get("code");
                String dataStoreName = (String) dataStoreNode.get("name");
                
                int dataStoreX = dataStoreStartX + i * (NODE_WIDTH + HORIZONTAL_SPACING);
                int dataStoreY = processY + VERTICAL_SPACING;
                
                // 获取原始坐标信息（如果存在）
                Integer origX = (Integer) dataStoreNode.get("x");
                Integer origY = (Integer) dataStoreNode.get("y");
                
                // 如果原始坐标存在且有效，使用原始坐标
                if (origX != null && origY != null && origX > 0 && origY > 0) {
                    dataStoreX = origX;
                    dataStoreY = origY;
                }
                
                // 生成唯一ID
                String dataStoreUniqueId = generateUniqueNodeId(dataStoreCode, nodeIdMap, nodeIdCounter);
                
                width = (Integer) dataStoreNode.get("width");
                height = (Integer) dataStoreNode.get("height");
                
                if (width == null) width = NODE_WIDTH;
                if (height == null) height = NODE_HEIGHT;
                
                builder.addRectangle(dataStoreUniqueId, dataStoreName, dataStoreX, dataStoreY, width, height, false);
                nodeIdMap.put(dataStoreCode, dataStoreUniqueId);
            }
            
            groupIndex++;
        }
        
        // 处理未连接的其他节点
        for (Map<String, Object> node : otherNodes) {
            String code = (String) node.get("code");
            String name = (String) node.get("name");
            String type = (String) node.get("type");
            
            // 计算节点位置
            int x = START_X + groupIndex * GROUP_SPACING;
            int y = START_Y;
            
            // 获取原始坐标信息（如果存在）
            Integer originalX = (Integer) node.get("x");
            Integer originalY = (Integer) node.get("y");
            
            // 如果原始坐标存在且有效，使用原始坐标
            if (originalX != null && originalY != null && originalX > 0 && originalY > 0) {
                x = originalX;
                y = originalY;
            }

            Integer width = (Integer) node.get("width");
            Integer height = (Integer) node.get("height");

            // 生成唯一ID
            String uniqueId = generateUniqueNodeId(code, nodeIdMap, nodeIdCounter);

            if (width == null) width = NODE_WIDTH;
            if (height == null) height = NODE_HEIGHT;

            switch (type) {
                case "ProcessModel":
                    builder.addUseCase(uniqueId, name, x, y, type, PROCESS_STYLE);
                    break;
                case "TerminatorModel":
                    builder.addActor(uniqueId, name, x, y, TERMINATOR_STYLE);
                    break;
                case "DataStoreModel":
                    builder.addRectangle(uniqueId, name, x, y, width, height, false);
                    break;
                default:
                    // 默认作为矩形处理
                    builder.addRectangle(uniqueId, name, x, y, width, height, false);
                    break;
            }
            
            // 将原始ID映射到唯一ID
            nodeIdMap.put(code, uniqueId);
        }
    }

    /**
     * 添加所有连接
     */
    private void addAllConnections(DrawioBuilder builder, List<Map<String, Object>> edges, Map<String, String> nodeIdMap, AtomicInteger nodeIdCounter) {
        for (Map<String, Object> edge : edges) {
            String code = (String) edge.get("code");
            String source = (String) edge.get("source");
            String target = (String) edge.get("target");

            // 获取或生成唯一ID
            String uniqueId = generateUniqueEdgeId(code, nodeIdMap, nodeIdCounter);
            String uniqueSource = nodeIdMap.get(source);
            String uniqueTarget = nodeIdMap.get(target);

            // 如果源节点或目标节点不存在，跳过该连接
            if (uniqueSource == null || uniqueTarget == null) {
                continue;
            }

            builder.addConnection(uniqueId, uniqueSource, uniqueTarget, CONNECTION_STYLE);
        }
    }

    /**
     * 生成节点的唯一ID
     */
    private String generateUniqueNodeId(String originalId, Map<String, String> nodeIdMap, AtomicInteger nodeIdCounter) {
        String uniqueId = originalId;
        // 如果ID已经存在，则添加后缀使其唯一
        if (nodeIdMap.containsKey(originalId)) {
            uniqueId = originalId + "_" + nodeIdCounter.incrementAndGet();
        } else {
            nodeIdMap.put(originalId, uniqueId);
        }
        return uniqueId;
    }

    /**
     * 生成连接的唯一ID
     */
    private String generateUniqueEdgeId(String originalId, Map<String, String> nodeIdMap, AtomicInteger nodeIdCounter) {
        String uniqueId = originalId;
        int counter = 0;
        // 确保连接ID也是唯一的
        while (nodeIdMap.containsValue(uniqueId)) {
            uniqueId = originalId + "_" + counter++;
        }
        nodeIdMap.put("edge_" + originalId, uniqueId);
        return uniqueId;
    }

    /**
     * 创建节点数据
     */
    private Map<String, Object> createNode(String code, String name, String type, int x, int y, int width, int height) {
        Map<String, Object> node = new HashMap<>();
        node.put("code", code);
        node.put("name", name);
        node.put("type", type);
        node.put("x", x);
        node.put("y", y);
        node.put("width", width);
        node.put("height", height);
        return node;
    }

    /**
     * 创建边数据
     */
    private Map<String, Object> createEdge(String code, String source, String target) {
        Map<String, Object> edge = new HashMap<>();
        edge.put("code", code);
        edge.put("source", source);
        edge.put("target", target);
        return edge;
    }

}