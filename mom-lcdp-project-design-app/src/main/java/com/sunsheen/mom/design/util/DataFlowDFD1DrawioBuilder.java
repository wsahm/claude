package com.sunsheen.mom.design.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.UseCaseDiagramRepository;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DataFlowDFD1DrawioBuilder {
    @Resource
    private DrawioBuilder drawioBuilder;

    @Resource
    private UseCaseDiagramRepository useCaseDiagramRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private SceneRepository sceneRepository;

    public String parseAndGenerateDrawio(String sourceData,String factoryId) {
        try {
            JsonNode root = objectMapper.readTree(sourceData);
            JsonNode nodes = root.get("nodes");
            JsonNode edges = root.get("edges");

            // 分组 以ProcessModel为中心
            Map<String, List<JsonNode>> processGroups = new HashMap<>();
            Map<String, JsonNode> nodeMap = new HashMap<>();
            Set<String> processNodeIds = new HashSet<>();

            // 存储ProcessModel对应的UseCaseDiagram列表
            Map<String, List<UseCaseDiagram>> processToUseCaseDiagrams = new HashMap<>();

            // 构建节点映射并识别ProcessModel节点
            for (JsonNode node : nodes) {
                String code = node.get("code").asText();
                nodeMap.put(code, node);

                if ("ProcessModel".equals(node.get("type").asText())) {
                    processNodeIds.add(code);
                    processGroups.put(code, new ArrayList<>());

                    // 查询对应的UseCaseDiagram
                    String processName = node.get("name").asText().replaceAll("【[^】]*】", "");
                    List<Scene> scenes = sceneRepository.findByFactoryId(factoryId);
                    for (Scene scene : scenes){
                        if(processName.equals(scene.getName())){
                            List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(scene.getId());
                            if (useCaseDiagrams != null && !useCaseDiagrams.isEmpty()) {
                                processToUseCaseDiagrams.put(code, useCaseDiagrams);
                            }
                        }
                    }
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
            return generateDrawioLayout(processGroups, edges, nodeMap, processToUseCaseDiagrams);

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
                                        JsonNode edges, Map<String, JsonNode> nodeMap,
                                        Map<String, List<UseCaseDiagram>> processToUseCaseDiagrams) {
        // 初始化构建器
        drawioBuilder.build();

        int canvasWidth = 3600;
        int canvasHeight = 3000;
        int groupWidth = 400;
        int groupHeight = 300;
        int horizontalSpacing = 200;
        int verticalSpacing = 160;

        int groupsPerRow = Math.max(1, (canvasWidth - 100) / (groupWidth + horizontalSpacing));
        int currentRow = 0;
        int currentCol = 0;

        Map<String, String> nodePositions = new HashMap<>();
        Set<String> usedIds = new HashSet<>();

        // 存储ProcessModel替换后的第一个和最后一个节点ID
        Map<String, String[]> processReplacementNodes = new HashMap<>();

        // 为每个分组计算位置并添加节点
        for (Map.Entry<String, List<JsonNode>> entry : processGroups.entrySet()) {
            String processId = entry.getKey();
            List<JsonNode> groupNodes = entry.getValue();

            if (groupNodes.isEmpty()) continue;

            // 计算分组位置
            int baseX = 100 + currentCol * (groupWidth + horizontalSpacing);
            int baseY = 100 + currentRow * (groupHeight + verticalSpacing);

            // 检查是否需要替换ProcessModel
            List<UseCaseDiagram> useCaseDiagrams = processToUseCaseDiagrams.get(processId);
            if (useCaseDiagrams != null && !useCaseDiagrams.isEmpty()) {
                // 替换ProcessModel为多个UseCaseDiagram图元
                String[] firstAndLastIds = addUseCaseDiagramsToGroup(useCaseDiagrams, baseX, baseY,
                        groupWidth, groupHeight, nodePositions, usedIds);
                processReplacementNodes.put(processId, firstAndLastIds);

                // 添加分组内的其他节点（围绕新的图元组）
                addOtherNodesToGroup(groupNodes, processId, baseX, baseY,
                        groupWidth, groupHeight, nodePositions, usedIds);
            } else {
                // 正常添加分组内的所有节点
                addNodesToGroup(groupNodes, baseX, baseY, groupWidth, groupHeight, nodePositions, usedIds);
            }

            // 更新行列位置
            currentCol++;
            if (currentCol >= groupsPerRow) {
                currentCol = 0;
                currentRow++;
            }
        }

        // 添加连接，处理ProcessModel替换的情况
        addConnections(edges, nodePositions, usedIds, processReplacementNodes);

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
            double radius = Math.min(groupWidth, groupHeight) * 0.65;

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

    private String[] addUseCaseDiagramsToGroup(List<UseCaseDiagram> useCaseDiagrams, int baseX, int baseY,
                                               int groupWidth, int groupHeight,
                                               Map<String, String> nodePositions, Set<String> usedIds) {
        int centerX = baseX + groupWidth / 2;
        int centerY = baseY + groupHeight / 2;

        // 三列布局参数
        int cols = 3;
        int nodeWidth = 80;
        int nodeHeight = 30;
        int horizontalSpacing = 20;
        int verticalSpacing = 20;

        // 计算起始位置，使图元组居中
        int totalWidth = cols * nodeWidth + (cols - 1) * horizontalSpacing;
        int startX = centerX - totalWidth / 2;
        int startY = centerY - (useCaseDiagrams.size() / cols + 1) * (nodeHeight + verticalSpacing) / 2;

        String firstNodeId = null;
        String lastNodeId = null;

        // 先创建所有节点，保存它们的ID
        List<String> nodeIds = new ArrayList<>();

        // 放置UseCaseDiagram图元，形成三列多行布局
        for (int i = 0; i < useCaseDiagrams.size(); i++) {
            UseCaseDiagram diagram = useCaseDiagrams.get(i);
            int row = i / cols;
            int col = i % cols;

            int x = startX + col * (nodeWidth + horizontalSpacing);
            int y = startY + row * (nodeHeight + verticalSpacing);

            String uniqueId = ensureUniqueId("ucd_" + diagram.getId(), usedIds);
            nodePositions.put("ucd_" + diagram.getId(), uniqueId);
            nodeIds.add(uniqueId);

            // 使用与ProcessModel相同的样式
            drawioBuilder.addUseCase(uniqueId, diagram.getName().replaceAll("【[^】]*】", ""), x, y, nodeWidth, nodeHeight,
                    "process", "html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.start");

            // 记录第一个和最后一个节点
            if (i == 0) {
                firstNodeId = uniqueId;
            }
            if (i == useCaseDiagrams.size() - 1) {
                lastNodeId = uniqueId;
            }
        }

        // 现在连接所有节点，形成链式结构
        for (int i = 0; i < nodeIds.size() - 1; i++) {
            String currentId = nodeIds.get(i);
            String nextId = nodeIds.get(i + 1);
            String edgeId = ensureUniqueId("conn_" + currentId + "_to_" + nextId, usedIds);

            drawioBuilder.addConnection(edgeId, currentId, nextId,
                    "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;edgeStyle=orthogonalEdgeStyle;");
        }

        return new String[]{firstNodeId, lastNodeId};
    }

    private void addOtherNodesToGroup(List<JsonNode> nodes, String processId, int baseX, int baseY,
                                      int groupWidth, int groupHeight,
                                      Map<String, String> nodePositions, Set<String> usedIds) {
        int centerX = baseX + groupWidth / 2;
        int centerY = baseY + groupHeight / 2;

        // 放置其他节点围绕中心（排除ProcessModel）
        int otherNodeCount = nodes.size() - 1; // 减去ProcessModel
        if (otherNodeCount > 0) {
            double angleStep = 2 * Math.PI / otherNodeCount;
            double radius = Math.min(groupWidth, groupHeight) * 0.60;

            int nodeIndex = 0;
            for (JsonNode node : nodes) {
                if ("ProcessModel".equals(node.get("type").asText())) continue;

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
                drawioBuilder.addUseCase(uniqueId, name.replaceAll("【[^】]*】", ""), x, y, 80,30,"process", "html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.start");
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

    private void addConnections(JsonNode edges, Map<String, String> nodePositions, Set<String> usedIds,
                                Map<String, String[]> processReplacementNodes) {
        for (JsonNode edge : edges) {
            String edgeId = edge.get("code").asText();
            String sourceId = edge.get("source").asText();
            String targetId = edge.get("target").asText();
            String name = edge.get("name").asText();

            // 处理ProcessModel被替换的情况
            String actualSourceId = getActualNodeId(sourceId, nodePositions, processReplacementNodes, true);
            String actualTargetId = getActualNodeId(targetId, nodePositions, processReplacementNodes, false);

            String uniqueEdgeId = ensureUniqueId(edgeId, usedIds);

            if (actualSourceId != null && actualTargetId != null) {
                if (name != null && !name.isEmpty() && !"null".equals(name)) {
                    // 有名称的连接
                    drawioBuilder.addConnection(uniqueEdgeId, actualSourceId, actualTargetId,
                            "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;edgeStyle=orthogonalEdgeStyle;");
                } else {
                    // 无名称的连接
                    drawioBuilder.addConnection(uniqueEdgeId, actualSourceId, actualTargetId,
                            "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;edgeStyle=orthogonalEdgeStyle;");
                }
            }
        }
    }

    private String getActualNodeId(String nodeId, Map<String, String> nodePositions,
                                   Map<String, String[]> processReplacementNodes, boolean isSource) {
        // 如果节点是ProcessModel且已被替换
        if (processReplacementNodes.containsKey(nodeId)) {
            String[] replacementNodes = processReplacementNodes.get(nodeId);
            // 源节点连接到最后一个替换节点，目标节点连接到第一个替换节点
            return isSource ? replacementNodes[1] : replacementNodes[0];
        }

        // 正常节点
        return nodePositions.get(nodeId);
    }

    /**
     * 构建指定ProcessModel相关的元素和连线
     * @param sourceData 源数据
     * @return Drawio XML
     */
    public String parseAndGenerateDrawioForProcess(String sourceData,Scene scene) {
        String processName = scene.getName();
        try {
            JsonNode root = objectMapper.readTree(sourceData);
            JsonNode nodes = root.get("nodes");
            JsonNode edges = root.get("edges");

            // 查找指定的ProcessModel节点
            JsonNode targetProcessNode = null;
            String targetProcessNodeId = null;
            Map<String, JsonNode> nodeMap = new HashMap<>();

            // 构建节点映射并查找目标ProcessModel
            for (JsonNode node : nodes) {
                String code = node.get("code").asText();
                nodeMap.put(code, node);

                if ("ProcessModel".equals(node.get("type").asText()) && processName.equals(node.get("name").asText().replaceAll("【[^】]*】", ""))) {
                    targetProcessNode = node;
                    targetProcessNodeId = code;
                    break;
                }
            }

            if (targetProcessNode == null) {
                return null;
            }

            // 创建只包含目标ProcessModel的分组
            Map<String, List<JsonNode>> processGroups = new HashMap<>();
            processGroups.put(targetProcessNodeId, new ArrayList<>());
            processGroups.get(targetProcessNodeId).add(targetProcessNode);

            // 存储ProcessModel对应的UseCaseDiagram列表
            Map<String, List<UseCaseDiagram>> processToUseCaseDiagrams = new HashMap<>();

            // 查询对应的UseCaseDiagram
            if (targetProcessNode.get("name").asText().replaceAll("【[^】]*】", "").equals(scene.getName())) {
                List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(scene.getId());
                if (useCaseDiagrams != null && !useCaseDiagrams.isEmpty()) {
                    processToUseCaseDiagrams.put(targetProcessNodeId, useCaseDiagrams);
                }
            }

            // 查找与目标ProcessModel相关的所有节点
            Set<String> relatedNodeIds = new HashSet<>();
            relatedNodeIds.add(targetProcessNodeId);

            // 查找所有相关节点
            findDirectlyConnectedNodes(targetProcessNodeId, edges, nodeMap, relatedNodeIds);

            // 将相关节点添加到分组中
            for (String nodeId : relatedNodeIds) {
                JsonNode node = nodeMap.get(nodeId);
                if (node != null && !node.equals(targetProcessNode)) {
                    // 限只添加 DataStoreModel 或 TerminatorModel 类型的节点
                    String nodeType = node.get("type").asText();
                    if ("DataStoreModel".equals(nodeType) || "TerminatorModel".equals(nodeType)) {
                        processGroups.get(targetProcessNodeId).add(node);
                    }
                }
            }

            // 过滤边，只保留与相关节点有关的边
            List<JsonNode> filteredEdges = new ArrayList<>();
            for (JsonNode edge : edges) {
                String sourceId = edge.get("source").asText();
                String targetId = edge.get("target").asText();

                if (relatedNodeIds.contains(sourceId) && relatedNodeIds.contains(targetId)) {
                    filteredEdges.add(edge);
                }
            }

            // 创建过滤后的edges节点
            JsonNode filteredEdgesNode = objectMapper.valueToTree(filteredEdges);

            // 生成图表布局
            return generateDrawioLayout(processGroups, filteredEdgesNode, nodeMap, processToUseCaseDiagrams);

        } catch (Exception e) {
            throw new RuntimeException("解析源数据失败", e);
        }
    }

    /**
     * 查找与指定节点直接相连的DataStoreModel和TerminatorModel节点
     */
    private void findDirectlyConnectedNodes(String nodeId, JsonNode edges, Map<String, JsonNode> nodeMap, Set<String> relatedNodeIds) {
        for (JsonNode edge : edges) {
            String sourceId = edge.get("source").asText();
            String targetId = edge.get("target").asText();

            String connectedNodeId = null;
            if (nodeId.equals(sourceId)) {
                connectedNodeId = targetId;
            } else if (nodeId.equals(targetId)) {
                connectedNodeId = sourceId;
            }

            if (connectedNodeId != null && !relatedNodeIds.contains(connectedNodeId)) {
                JsonNode connectedNode = nodeMap.get(connectedNodeId);
                if (connectedNode != null) {
                    relatedNodeIds.add(connectedNodeId);
                }
            }
        }
    }

}