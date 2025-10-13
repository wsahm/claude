package com.sunsheen.mom.design.buider.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ProcessModelDrawioParser {
    @Resource
    private DrawioBuilder drawioBuilder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String parseAndGenerateDrawio(String sourceData) {
        try {
            JsonNode root = objectMapper.readTree(sourceData);
            JsonNode nodes = root.get("nodes");
            JsonNode edges = root.get("edges");

            // 分组：以ProcessModel为中心
            Map<String, List<JsonNode>> processGroups = new HashMap<>();
            Map<String, JsonNode> nodeMap = new HashMap<>();
            Set<String> processNodeIds = new HashSet<>();

            // 构建节点映射并识别ProcessModel节点
            for (JsonNode node : nodes) {
                String code = node.get("code").asText();
                nodeMap.put(code, node);

                if ("ProcessModel".equals(node.get("type").asText())) {
                    processNodeIds.add(code);
                    processGroups.put(code, new ArrayList<>());
                }
            }

            // 为每个ProcessModel分组添加相关节点
            for (JsonNode node : nodes) {
                String nodeId = node.get("code").asText();
                String nodeType = node.get("type").asText();

                // ProcessModel节点自身就是分组中心
                if ("ProcessModel".equals(nodeType)) {
                    processGroups.get(nodeId).add(node);
                    continue;
                }

                // 查找与该节点相连的ProcessModel
                String connectedProcessModel = findConnectedProcessModel(node, edges, processNodeIds, nodeMap);
                if (connectedProcessModel != null) {
                    processGroups.get(connectedProcessModel).add(node);
                }
            }

            // 生成图表布局
            return generateDrawioLayout(processGroups, edges, nodeMap);

        } catch (Exception e) {
            throw new RuntimeException("解析源数据失败", e);
        }
    }

    private String findConnectedProcessModel(JsonNode node, JsonNode edges,
                                             Set<String> processNodeIds, Map<String, JsonNode> nodeMap) {
        String nodeId = node.get("code").asText();

        // 检查所有边，找到连接的ProcessModel
        for (JsonNode edge : edges) {
            String source = edge.get("source").asText();
            String target = edge.get("target").asText();

            if (nodeId.equals(source) && processNodeIds.contains(target)) {
                return target;
            }
            if (nodeId.equals(target) && processNodeIds.contains(source)) {
                return source;
            }
        }

        return null;
    }

    private String generateDrawioLayout(Map<String, List<JsonNode>> processGroups,
                                        JsonNode edges, Map<String, JsonNode> nodeMap) {
        // 初始化构建器
        drawioBuilder.build();

        int canvasWidth = 1800;
        int canvasHeight = 1200;
        int groupWidth = 400;
        int groupHeight = 300;
        int horizontalSpacing = 100;
        int verticalSpacing = 80;

        int groupsPerRow = Math.max(1, (canvasWidth - 100) / (groupWidth + horizontalSpacing));
        int currentRow = 0;
        int currentCol = 0;

        Map<String, String> nodePositions = new HashMap<>();
        Set<String> usedIds = new HashSet<>();

        // 为每个分组计算位置并添加节点
        for (Map.Entry<String, List<JsonNode>> entry : processGroups.entrySet()) {
            String processId = entry.getKey();
            List<JsonNode> groupNodes = entry.getValue();

            if (groupNodes.isEmpty()) continue;

            // 计算分组位置
            int baseX = 100 + currentCol * (groupWidth + horizontalSpacing);
            int baseY = 100 + currentRow * (groupHeight + verticalSpacing);

            // 添加分组内的节点
            addNodesToGroup(groupNodes, baseX, baseY, groupWidth, groupHeight, nodePositions, usedIds);

            // 更新行列位置
            currentCol++;
            if (currentCol >= groupsPerRow) {
                currentCol = 0;
                currentRow++;
            }
        }

        // 添加连接
        addConnections(edges, nodePositions, usedIds);

        return drawioBuilder.generateXml();
    }

    private void addNodesToGroup(List<JsonNode> nodes, int baseX, int baseY,
                                 int groupWidth, int groupHeight,
                                 Map<String, String> nodePositions, Set<String> usedIds) {
        int centerX = baseX + groupWidth / 2;
        int centerY = baseY + groupHeight / 2;

        // 首先放置ProcessModel在中心
        JsonNode processNode = nodes.stream()
                .filter(node -> "ProcessModel".equals(node.get("type").asText()))
                .findFirst()
                .orElse(nodes.get(0));

        placeNode(processNode, centerX - 60, centerY - 20, nodePositions, usedIds);

        // 放置其他节点围绕中心
        int otherNodeCount = nodes.size() - 1;
        if (otherNodeCount > 0) {
            double angleStep = 2 * Math.PI / otherNodeCount;
            double radius = Math.min(groupWidth, groupHeight) * 0.45; // 调发散程度的

            int nodeIndex = 0;
            for (JsonNode node : nodes) {
                if (node == processNode) continue;

                double angle = nodeIndex * angleStep;
                int nodeX = (int)(centerX + radius * Math.cos(angle) - 60);
                int nodeY = (int)(centerY + radius * Math.sin(angle) - 20);

                placeNode(node, nodeX, nodeY, nodePositions, usedIds);
                nodeIndex++;
            }
        }
    }

    private void placeNode(JsonNode node, int x, int y,
                           Map<String, String> nodePositions, Set<String> usedIds) {
        String nodeId = node.get("code").asText();
        String name = node.get("name").asText();
        String type = node.get("type").asText();

        // 确保ID唯一
        String uniqueId = ensureUniqueId(nodeId, usedIds);
        nodePositions.put(nodeId, uniqueId);

        // 根据节点类型调用不同的builder方法
        switch (type) {
            case "ProcessModel":
                drawioBuilder.addUseCase(uniqueId, name, x, y, 80,30,"process", "html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.start");
                break;
            case "TerminatorModel":
                drawioBuilder.addRectangle(uniqueId, name, x, y,100,30,false);
                break;
            case "DataStoreModel":
                drawioBuilder.addUseCase(uniqueId, name, x, y,  100,30,"datastore","html=1;dashed=0;whiteSpace=wrap;shape=partialRectangle;right=0;");
                break;
            default:
                drawioBuilder.addUseCase(uniqueId, name, x, y, "default", "ellipse;whiteSpace=wrap;html=1;fillColor=#fff2cc;strokeColor=#d6b656;");
        }
    }

    private String ensureUniqueId(String originalId, Set<String> usedIds) {
        if (!usedIds.contains(originalId)) {
            usedIds.add(originalId);
            return originalId;
        }

        // 如果ID重复，添加后缀
        int suffix = 1;
        String newId;
        do {
            newId = originalId + "_" + suffix;
            suffix++;
        } while (usedIds.contains(newId));

        usedIds.add(newId);
        return newId;
    }

    private void addConnections(JsonNode edges, Map<String, String> nodePositions, Set<String> usedIds) {
        for (JsonNode edge : edges) {
            String edgeId = edge.get("code").asText();
            String sourceId = edge.get("source").asText();
            String targetId = edge.get("target").asText();
            String name = edge.get("name").asText();

            String uniqueSourceId = nodePositions.get(sourceId);
            String uniqueTargetId = nodePositions.get(targetId);
            String uniqueEdgeId = ensureUniqueId(edgeId, usedIds);

            if (uniqueSourceId != null && uniqueTargetId != null) {
                if (name != null && !name.isEmpty() && !"null".equals(name)) {
                    // 有名称的连接
                    drawioBuilder.addConnection(uniqueEdgeId, uniqueSourceId, uniqueTargetId,
                            "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;edgeStyle=orthogonalEdgeStyle;");
                    // 添加文字标签
//                    String textId = uniqueEdgeId + "_text";
//                    drawioBuilder.addText(ensureUniqueId(textId, usedIds), name, uniqueEdgeId);
                } else {
                    // 无名称的连接
                    drawioBuilder.addConnection(uniqueEdgeId, uniqueSourceId, uniqueTargetId,
                            "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;edgeStyle=orthogonalEdgeStyle;");
                }
            }
        }
    }
}