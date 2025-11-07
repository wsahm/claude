package com.sunsheen.mom.design.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.buider.DrawioBuilder;
import com.sunsheen.mom.design.pojo.entity.BusinessProcessDiagram;
import com.sunsheen.mom.design.pojo.entity.DataFlowDiagram;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import com.sunsheen.mom.design.repository.BusinessProcessDiagramRepository;
import com.sunsheen.mom.design.repository.DataFlowDiagramRepository;
import com.sunsheen.mom.design.repository.SceneRepository;
import com.sunsheen.mom.design.repository.UseCaseDiagramRepository;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.*;

@Component
public class DataFlowDFD1DrawioBuilder {
    @Resource
    private DrawioBuilder drawioBuilder;
    @Resource
    private UseCaseDiagramRepository useCaseDiagramRepository;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private SceneRepository sceneRepository;
    @Resource
    private DataFlowDiagramRepository dataFlowDiagramRepository;
    @Resource
    private DataFlowDFD0DrawioBuilder dataFlowDFD0DrawioBuilder;
    @Resource
    private BusinessProcessDiagramRepository businessProcessDiagramRepository;

    public String parseAndGenerateDrawio(String sourceData, String factoryId) {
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
            // 存储ProcessModel对应的DataFlowDiagram
            Map<String, DataFlowDiagram> processToDataFlowDiagram = new HashMap<>();

            // 构建节点映射并识别ProcessModel节点
            for (JsonNode node : nodes) {
                String code = node.get("code").asText();
                nodeMap.put(code, node);

                if ("ProcessModel".equals(node.get("type").asText())) {
                    processNodeIds.add(code);
                    processGroups.put(code, new ArrayList<>());

                    // 查询对应的UseCaseDiagram和DataFlowDiagram
                    String processName = node.get("name").asText().replaceAll("【[^】]*】", "");
                    List<Scene> scenes = sceneRepository.findByFactoryId(factoryId);
                    for (Scene scene : scenes) {
                        if (processName.equals(scene.getName())) {
                            // 查询UseCaseDiagram
                            List<UseCaseDiagram> useCaseDiagrams = useCaseDiagramRepository.findBySceneId(scene.getId());
                            if (useCaseDiagrams != null && !useCaseDiagrams.isEmpty()) {
                                processToUseCaseDiagrams.put(code, useCaseDiagrams);
                            }

                            // 查询DataFlowDiagram
                            DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(scene.getId());
                            if (dataFlowDiagram != null && dataFlowDiagram.getDfd1DrawioContent() != null
                                    && !dataFlowDiagram.getDfd1DrawioContent().trim().isEmpty()) {
                                processToDataFlowDiagram.put(code, dataFlowDiagram);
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
            return generateDrawioLayout(processGroups, edges, nodeMap, processToUseCaseDiagrams, processToDataFlowDiagram, factoryId);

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
                                        Map<String, List<UseCaseDiagram>> processToUseCaseDiagrams,
                                        Map<String, DataFlowDiagram> processToDataFlowDiagram, String factoryId) {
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

            // 检查是否有DataFlowDiagram
            DataFlowDiagram dataFlowDiagram = processToDataFlowDiagram.get(processId);
            if (dataFlowDiagram != null) {
                // 使用DataFlowDiagram内容替换整个组
                String[] firstAndLastIds = addDataFlowDiagramToGroup(dataFlowDiagram, baseX, baseY,
                        groupWidth, groupHeight, nodePositions, usedIds);
                processReplacementNodes.put(processId, firstAndLastIds);
            }
            // 检查是否需要替换ProcessModel为UseCaseDiagram
            else if (processToUseCaseDiagrams.containsKey(processId)) {
                List<UseCaseDiagram> useCaseDiagrams = processToUseCaseDiagrams.get(processId);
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

    /**
     * 添加DataFlowDiagram到分组 - 使用现有的DFD1内容
     */
    private String[] addDataFlowDiagramToGroup(DataFlowDiagram dataFlowDiagram, int baseX, int baseY,
                                               int groupWidth, int groupHeight,
                                               Map<String, String> nodePositions, Set<String> usedIds) {
        try {
            String dfd1Content = dataFlowDiagram.getDfd1DrawioContent();

            // 计算组的中心位置
            int centerX = baseX + groupWidth / 2;
            int centerY = baseY + groupHeight / 2;

            // 使用固定偏移，不进行缩放，保持图的原大小
            int offsetX = centerX - 200; // 向左偏移200，图在中心偏左
            int offsetY = centerY - 150; // 向上偏移150，图在中心偏上

            // 添加DFD1图的所有元素，不缩放
            return addDiagramWithSimpleOffset(dfd1Content, offsetX, offsetY, nodePositions, usedIds);

        } catch (Exception e) {
            throw new RuntimeException("添加DataFlowDiagram到分组失败: " + e.getMessage(), e);
        }
    }

    /**
     * 简单偏移方式添加图表 - 不缩放，保持原大小
     */
    private String[] addDiagramWithSimpleOffset(String dfd1Content, int offsetX, int offsetY,
                                                Map<String, String> nodePositions, Set<String> usedIds) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(dfd1Content)));

            NodeList cells = doc.getElementsByTagName("mxCell");
            Set<String> usedLocalIds = new HashSet<>();
            Map<String, String> idMapping = new HashMap<>();
            List<String> allNodeIds = new ArrayList<>();

            // 第一遍：处理所有节点
            for (int i = 0; i < cells.getLength(); i++) {
                Element cell = (Element) cells.item(i);
                String cellId = cell.getAttribute("id");

                // 跳过根单元格和边
                if ("0".equals(cellId) || "1".equals(cellId) || "1".equals(cell.getAttribute("edge"))) {
                    continue;
                }

                // 确保ID唯一并记录映射
                String uniqueId = ensureUniqueId(cellId, usedIds);
                idMapping.put(cellId, uniqueId);
                usedLocalIds.add(uniqueId);

                // 处理节点，只应用偏移，不缩放
                processNodeWithOffset(cell, offsetX, offsetY, uniqueId, usedIds);

                // 记录节点ID
                allNodeIds.add(uniqueId);
            }

            // 第二遍：处理所有边
            for (int i = 0; i < cells.getLength(); i++) {
                Element cell = (Element) cells.item(i);
                String cellId = cell.getAttribute("id");
                String edge = cell.getAttribute("edge");

                if (!"1".equals(edge)) {
                    continue;
                }

                String sourceId = cell.getAttribute("source");
                String targetId = cell.getAttribute("target");
                String style = cell.getAttribute("style");

                String uniqueSourceId = idMapping.get(sourceId);
                String uniqueTargetId = idMapping.get(targetId);
                String uniqueEdgeId = ensureUniqueId(cellId, usedIds);

                if (uniqueSourceId != null && uniqueTargetId != null) {
                    String edgeStyle = "rounded=0;orthogonalLoop=1;jettySize=auto;html=1;edgeStyle=orthogonalEdgeStyle;";
                    if (style != null && !style.isEmpty()) {
                        edgeStyle = style;
                    }
                    drawioBuilder.addConnection(uniqueEdgeId, uniqueSourceId, uniqueTargetId, edgeStyle);
                }
            }

            if (!allNodeIds.isEmpty()) {
                return new String[]{allNodeIds.get(0), allNodeIds.get(allNodeIds.size() - 1)};
            }
            return new String[]{"", ""};

        } catch (Exception e) {
            throw new RuntimeException("添加图表偏移失败: " + e.getMessage(), e);
        }
    }

    /**
     * 处理节点并应用偏移（不缩放）
     */
    private void processNodeWithOffset(Element cell, int offsetX, int offsetY,
                                       String uniqueId, Set<String> usedIds) {
        String value = cell.getAttribute("value");
        String style = cell.getAttribute("style");

        Element geometry = getChildElement(cell, "mxGeometry");
        if (geometry != null) {
            String xStr = geometry.getAttribute("x");
            String yStr = geometry.getAttribute("y");
            String widthStr = geometry.getAttribute("width");
            String heightStr = geometry.getAttribute("height");

            if (!xStr.isEmpty() && !yStr.isEmpty()) {
                // 只应用偏移，不缩放
                int x = (int) Double.parseDouble(xStr) + offsetX;
                int y = (int) Double.parseDouble(yStr) + offsetY;
                int width = !widthStr.isEmpty() ? (int) Double.parseDouble(widthStr) : 80;
                int height = !heightStr.isEmpty() ? (int) Double.parseDouble(heightStr) : 30;

                // 根据样式添加节点
                if (style.contains("shape=mxgraph.dfd.start")) {
                    // ProcessModel
                    drawioBuilder.addUseCase(uniqueId, value, x, y, width, height,
                            "process", "html=1;dashed=0;whiteSpace=wrap;shape=mxgraph.dfd.start");
                } else if (style.contains("shape=partialRectangle")) {
                    // DataStoreModel
                    drawioBuilder.addUseCase(uniqueId, value, x, y, width, height,
                            "datastore", "html=1;dashed=0;whiteSpace=wrap;shape=partialRectangle;right=0;");
                } else if (style.contains("ellipse")) {
                    // 默认椭圆节点
                    drawioBuilder.addUseCase(uniqueId, value, x, y, "default",
                            "ellipse;whiteSpace=wrap;html=1;fillColor=#fff2cc;strokeColor=#d6b656;");
                } else {
                    // 矩形节点
                    drawioBuilder.addRectangle(uniqueId, value, x, y, width, height, false);
                }
            }
        }
    }

    private void addNodesToGroup(List<JsonNode> nodes, int baseX, int baseY,
                                 int groupWidth, int groupHeight,
                                 Map<String, String> nodePositions, Set<String> usedIds) {
        int centerX = baseX + groupWidth / 2;
        int centerY = baseY + groupHeight / 2;

        // 放置ProcessModel在中心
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

        // 连接所有节点，形成链式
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

        // 放置其他节点围绕中心,排除ProcessModel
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

    private Element getChildElement(Element parent, String tagName) {
        if (parent == null) return null;

        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element && tagName.equals(child.getNodeName())) {
                return (Element) child;
            }
        }
        return null;
    }

    /**
     * 生成DFD1数据流图
     */
    public String generateDfd1(String factoryId, String bpdId) {
        try {
            // 获取该工厂下的所有场景
            List<Scene> scenes = sceneRepository.findByFactoryId(factoryId);
            if (scenes.isEmpty()) {
                throw new RuntimeException("未找到工厂ID对应的场景: " + factoryId);
            }

            // 存储所有场景的数据流图内容
            List<String> allDfd1Contents = new ArrayList<>();
            boolean hasDfd1 = false;

            // 遍历场景，收集数据流图内容
            for (Scene scene : scenes) {
                DataFlowDiagram dataFlowDiagram = dataFlowDiagramRepository.findBySceneId(scene.getId());
                if (dataFlowDiagram != null && dataFlowDiagram.getDfd1DrawioContent() != null
                        && !dataFlowDiagram.getDfd1DrawioContent().trim().isEmpty()) {
                    String dfd1Content = dataFlowDiagram.getDfd1DrawioContent();
                    allDfd1Contents.add(dfd1Content);
                    hasDfd1 = true;
                }
            }

            if (!hasDfd1) {
                // 如果没有DFD1内容，返回null或者可以调用DFD0的生成方法
                BusinessProcessDiagram businessProcessDiagram = businessProcessDiagramRepository.findById(bpdId).orElseThrow();
                return dataFlowDFD0DrawioBuilder.parseAndGenerateDrawio(businessProcessDiagram.getDataFlowDiagram());
            }

            // 合并所有场景的数据流图
            return mergeDfd1DrawioContents(allDfd1Contents);

        } catch (Exception e) {
            throw new RuntimeException("生成DFD1数据流图失败: " + e.getMessage(), e);
        }
    }

    /**
     * 合并多个场景的DFD1 DrawIO XML内容，保持各图原有布局
     */
    private String mergeDfd1DrawioContents(List<String> dfd1Contents) {
        if (dfd1Contents.isEmpty()) {
            return null;
        }

        if (dfd1Contents.size() == 1) {
            // 如果只有一个场景有DFD1，直接返回
            return dfd1Contents.get(0);
        }

        try {
            // 初始化构建器
            drawioBuilder.build();

            // 计算每个图的边界，确定合适的偏移量
            List<DiagramBounds> diagramBoundsList = calculateDiagramBounds(dfd1Contents);

            // 画布尺寸
            int canvasWidth = 3600;
            int canvasHeight = 3000;
            int margin = 50;

            // 计算每行最多放置几个图
            int maxDiagramsPerRow = 2;
            int diagramsPerRow = Math.min(maxDiagramsPerRow, dfd1Contents.size());

            // 计算行数
            int rows = (dfd1Contents.size() + diagramsPerRow - 1) / diagramsPerRow;

            // 计算每个图分配的空间
            int availableWidth = canvasWidth - 2 * margin;
            int availableHeight = canvasHeight - 2 * margin;
            int cellWidth = availableWidth / diagramsPerRow;
            int cellHeight = availableHeight / rows;

            // 调整整体向上偏移
            int topOffset = -900;

            // 处理每个数据流图
            for (int i = 0; i < dfd1Contents.size(); i++) {
                String dfd1Content = dfd1Contents.get(i);
                DiagramBounds bounds = diagramBoundsList.get(i);

                // 计算行列位置
                int row = i / diagramsPerRow;
                int col = i % diagramsPerRow;

                // 计算该图在画布中的起始位置
                int horizontalSpacing = -300;
                int verticalSpacing = 10;

                int cellStartX = margin + col * (cellWidth + horizontalSpacing);
                int cellStartY = margin + row * (cellHeight + verticalSpacing) + topOffset;

                // 计算偏移量，让图在分配的空间内居中
                int offsetX = cellStartX - bounds.minX + (cellWidth - bounds.width) / 2;
                int offsetY = cellStartY - bounds.minY + (cellHeight - bounds.height) / 2;

                // 确保偏移量不会让图超出边界
                offsetX = Math.max(margin, offsetX);
                offsetY = Math.max(margin, offsetY);

                // 解析并添加该图的所有单元格
                addDiagramWithSimpleOffset(dfd1Content, offsetX, offsetY, new HashMap<>(), new HashSet<>());
            }

            return drawioBuilder.generateXml();

        } catch (Exception e) {
            throw new RuntimeException("合并DFD1 DrawIO内容失败: " + e.getMessage(), e);
        }
    }

    /**
     * 计算每个图的边界
     */
    private List<DiagramBounds> calculateDiagramBounds(List<String> dfd1Contents) throws Exception {
        List<DiagramBounds> boundsList = new ArrayList<>();

        for (String dfd1Content : dfd1Contents) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(dfd1Content)));

            NodeList cells = doc.getElementsByTagName("mxCell");

            int minX = Integer.MAX_VALUE;
            int minY = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE;
            int maxY = Integer.MIN_VALUE;
            boolean hasValidGeometry = false;

            for (int i = 0; i < cells.getLength(); i++) {
                Element cell = (Element) cells.item(i);
                String cellId = cell.getAttribute("id");

                // 跳过根单元格
                if ("0".equals(cellId) || "1".equals(cellId)) {
                    continue;
                }

                // 处理几何信息
                Element geometry = getChildElement(cell, "mxGeometry");
                if (geometry != null) {
                    String xStr = geometry.getAttribute("x");
                    String yStr = geometry.getAttribute("y");
                    String widthStr = geometry.getAttribute("width");
                    String heightStr = geometry.getAttribute("height");

                    if (!xStr.isEmpty() && !yStr.isEmpty()) {
                        int x = (int) Double.parseDouble(xStr);
                        int y = (int) Double.parseDouble(yStr);
                        int width = !widthStr.isEmpty() ? (int) Double.parseDouble(widthStr) : 80;
                        int height = !heightStr.isEmpty() ? (int) Double.parseDouble(heightStr) : 30;

                        minX = Math.min(minX, x);
                        minY = Math.min(minY, y);
                        maxX = Math.max(maxX, x + width);
                        maxY = Math.max(maxY, y + height);
                        hasValidGeometry = true;
                    }
                }
            }

            // 如果没有有效的几何信息，使用默认值
            if (!hasValidGeometry) {
                boundsList.add(new DiagramBounds(0, 0, 600, 400));
            } else {
                int padding = 5;
                boundsList.add(new DiagramBounds(
                        Math.max(0, minX - padding),
                        Math.max(0, minY - padding),
                        maxX + padding,
                        maxY + padding
                ));
            }
        }

        return boundsList;
    }

    /**
     * 辅助类，存储图的边界信息
     */
    private static class DiagramBounds {
        int minX;
        int minY;
        int maxX;
        int maxY;
        int width;
        int height;

        DiagramBounds(int minX, int minY, int maxX, int maxY) {
            this.minX = minX;
            this.minY = minY;
            this.maxX = maxX;
            this.maxY = maxY;
            this.width = maxX - minX;
            this.height = maxY - minY;
        }
    }
}