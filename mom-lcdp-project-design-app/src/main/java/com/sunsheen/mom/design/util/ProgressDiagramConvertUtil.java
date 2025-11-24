package com.sunsheen.mom.design.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.design.pojo.entity.Scene;
import com.sunsheen.mom.design.repository.SceneRepository;

import java.io.IOException;
import java.io.StringWriter;
import java.util.*;

public class ProgressDiagramConvertUtil {

    private static final ObjectMapper mapper = new ObjectMapper();

    // 定义泳道顺序
    private static final List<String> LANES = Arrays.asList("计划", "生产", "质量", "物流", "资源");

    private static freemarker.template.Configuration getFreemarkerConfig() {
        return SpringContextHolder.getFreemarkerConfig();
    }

    private static SceneRepository getSceneRepository() {
        return SpringContextHolder.getSceneRepository();
    }



    public static String getMetaJson(String inputJson,String id,String name,String factoryId){
        try {
            Map<String, Object> dataModel = new HashMap<>();
            dataModel.put("id",id);
            dataModel.put("name", name);
            dataModel.put("source", convert(inputJson,factoryId));

            freemarker.template.Template template = getFreemarkerConfig().getTemplate("/devPlatform/FactoryProcess.ftl");
            StringWriter writer = new StringWriter();
            template.process(dataModel, writer);
            return writer.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 将输入的 JSON 字符串转换为目标格式的 JSON 字符串
     *
     * @param inputJson 输入的 JSON 字符串
     * @return 转换后的 JSON 字符串
     * @throws IOException 如果 JSON 解析或生成失败
     */
    public static String convert(String inputJson,String factoryId) throws IOException {
        ObjectNode root0 = (ObjectNode) mapper.readTree(inputJson);
        ArrayNode nodes0 = (ArrayNode) root0.get("nodes");

        // 构建输出结构
        ObjectNode output = mapper.createObjectNode();
        output.put("original", "create");
        ArrayNode cells = mapper.createArrayNode();
        output.set("flow", mapper.createObjectNode().set("cells", cells));

        // 创建泳道lane
        Map<String, String> laneIdMap = new HashMap<>();
        for (int i = 0; i < LANES.size(); i++) {
            String laneName = LANES.get(i);
            ObjectNode lane = createLane(laneName, i);
            cells.add(lane);
            laneIdMap.put(laneName, lane.get("id").asText());
        }

        // 提取所有 ActionModel 节点
        List<ObjectNode> actionNodes = new ArrayList<>();
        extractActionNodes(nodes0, actionNodes);

        if (actionNodes.isEmpty()) {
            throw new IllegalArgumentException("No ActionModel found in input.");
        }

        // 创建开始节点
        ObjectNode startNode = createStartNode(130, 109);
        cells.add(startNode);
        String prevNodeId = startNode.get("id").asText();

        // 默认放入"质量"泳道（y=320 + 偏移）
        int baseY = 369; // 更贴近示例中的 y=369
        int startX = 236;

        for (int i = 0; i < actionNodes.size(); i++) {
            ObjectNode action = actionNodes.get(i);
            String name = action.get("name").asText();
            int x = startX + i * 150; // 水平间隔
            int y = baseY;

            ObjectNode taskNode = createTaskNode(name, x, y,factoryId);
            cells.add(taskNode);

            // 连接前一个节点到当前节点
            cells.add(createEdge(prevNodeId, taskNode.get("id").asText()));
            prevNodeId = taskNode.get("id").asText();
        }

        // 创建结束节点
        ObjectNode endNode = createEndNode(1102, 629);
        cells.add(endNode);
        cells.add(createEdge(prevNodeId, endNode.get("id").asText()));

        // 返回 JSON 字符串
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(output);
    }

    private static void extractActionNodes(ArrayNode nodes, List<ObjectNode> result) {
        if (nodes == null) return;
        for (var node : nodes) {
            ObjectNode n = (ObjectNode) node;
            String type = n.get("type").asText();
            if ("ActionModel".equals(type)) {
                result.add(n);
            } else {
                // 递归子节点
                var children = n.get("children");
                if (children != null && children.isArray()) {
                    extractActionNodes((ArrayNode) children, result);
                }
            }
        }
    }

    private static ObjectNode createLane(String name, int index) {
        ObjectNode lane = mapper.createObjectNode();
        lane.put("visible", true);
        lane.putObject("size").put("width", 1150).put("height", 130);
        lane.put("shape", "lane");
        lane.putObject("data").putObject("contextMenu").put("open", false);
        lane.putObject("position").put("x", 60).put("y", 60 + index * 130);
        lane.put("id", String.valueOf(index + 1));
        // 添加换行：每个字符后加 \n（注意开头不加）
        StringBuilder textWithNewlines = new StringBuilder();
        for (char c : name.toCharArray()) {
            textWithNewlines.append(c).append('\n');
        }
        lane.putObject("attrs").putObject("text").put("text", textWithNewlines.toString());
        lane.put("zIndex", 50);
        return lane;
    }

    private static ObjectNode createStartNode(int x, int y) {
        ObjectNode node = mapper.createObjectNode();
        node.put("view", "vue-shape-view");
        node.putObject("size").put("width", 32).put("height", 32);
        node.put("shape", "start-node");

        ObjectNode data = node.putObject("data");
        data.putObject("contextMenu").put("open", false);
        data.put("name", "开始");

        node.put("effect", mapper.createArrayNode().add("data"));
        node.putObject("position").put("x", x).put("y", y);
        node.put("id", UUID.randomUUID().toString());
        addCenterPort(node);
        node.put("zIndex", 51);
        return node;
    }

    private static ObjectNode createEndNode(int x, int y) {
        ObjectNode node = mapper.createObjectNode();
        node.put("view", "vue-shape-view");
        node.putObject("size").put("width", 32).put("height", 32);
        node.put("shape", "end-node");

        ObjectNode data = node.putObject("data");
        data.putObject("contextMenu").put("open", false);
        data.put("name", "结束");

        node.put("effect", mapper.createArrayNode().add("data"));
        node.putObject("position").put("x", x).put("y", y);
        node.put("id", UUID.randomUUID().toString());
        addCenterPort(node);
        node.put("zIndex", 52);
        return node;
    }

    private static ObjectNode createTaskNode(String name, int x, int y,String factoryId) {
        ObjectNode node = mapper.createObjectNode();
        node.put("view", "vue-shape-view");
        node.putObject("size").put("width", 32).put("height", 32);
        node.put("shape", "task-node");

        ObjectNode data = node.putObject("data");

        // 查找有无关联场景
        Scene scenefirst = getSceneRepository().findByFactoryId(factoryId).stream().filter(scene -> name.equals(scene.getName())).toList().getFirst();
        if (scenefirst != null){
            data.put("sceneCode", Constants.SCENE_CODE_PREFIX_CJ+scenefirst.getId());
        }else {
            data.put("sceneCode", "");
        }

        data.putObject("contextMenu").put("open", false);
        data.put("name", name);

        node.put("effect", mapper.createArrayNode().add("data"));
        node.putObject("position").put("x", x).put("y", y);
        node.put("id", UUID.randomUUID().toString());
        addCenterPort(node);

        // 构建 tools.items
        ObjectNode toolItem = mapper.createObjectNode();
        ObjectNode args = toolItem.putObject("args");
        args.put("x", 0);
        args.put("y", 34);
        args.putObject("attrs").put("backgroundColor", "#ffffff");
        toolItem.put("name", "node-editor");

        node.putObject("tools")
                .set("items", mapper.createArrayNode().add(toolItem));

        node.put("zIndex", 53);
        return node;
    }

    private static void addCenterPort(ObjectNode node) {
        ObjectNode ports = mapper.createObjectNode();
        ObjectNode groups = mapper.createObjectNode();
        ObjectNode center = mapper.createObjectNode();

        center.putObject("position")
                .putObject("args").put("x", 16).put("y", 16)
                .put("name", "absolute");

        center.putObject("attrs").putObject("circle")
                .put("r", 18)
                .put("fill", "transparent")
                .put("magnet", true)
                .put("stroke", "transparent");

        groups.set("center", center);
        ports.set("groups", groups);

        ArrayNode items = mapper.createArrayNode();
        items.add(mapper.createObjectNode().put("id", "center").put("group", "center"));
        ports.set("items", items);

        node.set("ports", ports);
    }

    private static ObjectNode createEdge(String sourceId, String targetId) {
        ObjectNode edge = mapper.createObjectNode();
        edge.put("shape", "edge");
        edge.put("id", UUID.randomUUID().toString());

        edge.putObject("source")
                .put("port", "center")
                .put("cell", sourceId);

        edge.putObject("target")
                .put("port", "center")
                .put("cell", targetId);

        edge.putObject("attrs").putObject("line")
                .put("strokeWidth", 1)
                .put("stroke", "#8f8f8f");

        edge.put("zIndex", 54); // 简化处理，实际可递增
        return edge;
    }

    /**
     *转换为 JSON 数据结构 ObjectNode
     */
    public static ObjectNode convertToJsonNode(String inputJson, String factoryId) throws IOException {
        ObjectNode root0 = (ObjectNode) mapper.readTree(inputJson);
        ArrayNode nodes0 = (ArrayNode) root0.get("nodes");

        // 构建输出结构
        ObjectNode output = mapper.createObjectNode();
        output.put("original", "create");
        ArrayNode cells = mapper.createArrayNode();
        output.set("flow", mapper.createObjectNode().set("cells", cells));

        // 创建泳道 lane
        Map<String, String> laneIdMap = new HashMap<>();
        for (int i = 0; i < LANES.size(); i++) {
            String laneName = LANES.get(i);
            ObjectNode lane = createLane(laneName, i);
            cells.add(lane);
            laneIdMap.put(laneName, lane.get("id").asText());
        }

        // 提取所有 ActionModel 节点
        List<ObjectNode> actionNodes = new ArrayList<>();
        extractActionNodes(nodes0, actionNodes);
        if (actionNodes.isEmpty()) {
            throw new IllegalArgumentException("No ActionModel found in input.");
        }

        // 创建开始节点
        ObjectNode startNode = createStartNode(130, 109);
        cells.add(startNode);
        String prevNodeId = startNode.get("id").asText();

        // 默认放入"质量"泳道（y=369）
        int baseY = 369;
        int startX = 236;
        for (int i = 0; i < actionNodes.size(); i++) {
            ObjectNode action = actionNodes.get(i);
            String name = action.get("name").asText();
            int x = startX + i * 150;
            int y = baseY;
            ObjectNode taskNode = createTaskNode(name, x, y, factoryId);
            cells.add(taskNode);
            cells.add(createEdge(prevNodeId, taskNode.get("id").asText()));
            prevNodeId = taskNode.get("id").asText();
        }

        // 创建结束节点
        ObjectNode endNode = createEndNode(1102, 629);
        cells.add(endNode);
        cells.add(createEdge(prevNodeId, endNode.get("id").asText()));
        return output;
    }

}