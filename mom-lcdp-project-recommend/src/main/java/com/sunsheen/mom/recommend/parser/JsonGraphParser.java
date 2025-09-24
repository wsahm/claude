// JsonGraphParser.java
package com.sunsheen.mom.recommend.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.recommend.model.Graph;
import com.sunsheen.mom.recommend.model.GraphEdge;
import com.sunsheen.mom.recommend.model.GraphNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JsonGraphParser {
    private static final Logger logger = LoggerFactory.getLogger(JsonGraphParser.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public Graph parseJsonToGraph(String filePath, String graphName) throws IOException {
        logger.info("Parsing JSON file: {}", filePath);
        Graph graph = new Graph(graphName);

        JsonNode rootNode = objectMapper.readTree(new File(filePath));

        // 解析场景节点
        if (rootNode.has("scenes")) {
            parseScenes(rootNode.get("scenes"), graph);
        }

        // 解析场景单元节点
        if (rootNode.has("sceneUnits")) {
            parseSceneUnits(rootNode.get("sceneUnits"), graph);
        }

        // 解析角色节点
        if (rootNode.has("roles")) {
            parseRoles(rootNode.get("roles"), graph);
        }

        // 解析业务对象节点
        if (rootNode.has("businessObject")) {
            parseBusinessObjects(rootNode.get("businessObject"), graph);
        }

        // 解析接口节点
        if (rootNode.has("interfaces")) {
            parseInterfaces(rootNode.get("interfaces"), graph);
        }

        logger.info("Graph created with {} nodes and {} edges",
                graph.getNodes().size(), graph.getEdges().size());
        return graph;
    }

    private void parseScenes(JsonNode scenesNode, Graph graph) {
        for (JsonNode sceneNode : scenesNode) {
            String id = sceneNode.has("id") ? sceneNode.get("id").asText() : UUID.randomUUID().toString();
            String name = sceneNode.has("name") ? sceneNode.get("name").asText() : "Unnamed Scene";
            String businessDomain = sceneNode.has("businessDomain") ? sceneNode.get("businessDomain").asText() : "";

            GraphNode node = new GraphNode(id, name, "Scene");
            node.addAttribute("businessDomain", businessDomain);
            graph.addNode(node);

            // 添加关联场景的关系
            if (sceneNode.has("relatedScenes") && !sceneNode.get("relatedScenes").isNull()) {
                JsonNode relatedScenes = sceneNode.get("relatedScenes");
                if (relatedScenes.isArray()) {
                    for (JsonNode relatedScene : relatedScenes) {
                        if (relatedScene.isTextual()) {
                            graph.addEdge(new GraphEdge(id, relatedScene.asText(), "relatedTo"));
                        }
                    }
                }
            }
        }
    }

    private void parseSceneUnits(JsonNode sceneUnitsNode, Graph graph) {
        for (JsonNode sceneUnitNode : sceneUnitsNode) {
            String id = sceneUnitNode.has("id") ? sceneUnitNode.get("id").asText() : UUID.randomUUID().toString();
            String name = sceneUnitNode.has("name") ? sceneUnitNode.get("name").asText() : "Unnamed SceneUnit";
            String sceneUnitType = sceneUnitNode.has("sceneUnitType") ?
                    (sceneUnitNode.get("sceneUnitType").isNull() ? "" : sceneUnitNode.get("sceneUnitType").asText()) : "";
            String role = sceneUnitNode.has("role") ?
                    (sceneUnitNode.get("role").isNull() ? "" : sceneUnitNode.get("role").asText()) : "";

            GraphNode node = new GraphNode(id, name, "SceneUnit");
            node.addAttribute("sceneUnitType", sceneUnitType);
            node.addAttribute("role", role);
            graph.addNode(node);

            // 添加归属场景的关系
            if (sceneUnitNode.has("belongingScene") && !sceneUnitNode.get("belongingScene").isNull()) {
                String belongingScene = sceneUnitNode.get("belongingScene").asText();
                graph.addEdge(new GraphEdge(id, belongingScene, "belongsTo"));
            }

            // 添加关联场景单元的关系
            if (sceneUnitNode.has("relatedSceneUnits") && !sceneUnitNode.get("relatedSceneUnits").isNull()) {
                JsonNode relatedSceneUnits = sceneUnitNode.get("relatedSceneUnits");
                if (relatedSceneUnits.isArray()) {
                    for (JsonNode relatedSceneUnit : relatedSceneUnits) {
                        if (relatedSceneUnit.isTextual()) {
                            graph.addEdge(new GraphEdge(id, relatedSceneUnit.asText(), "relatedTo"));
                        }
                    }
                }
            }

            // 添加关联场景的关系
            if (sceneUnitNode.has("relatedScenes") && !sceneUnitNode.get("relatedScenes").isNull()) {
                JsonNode relatedScenes = sceneUnitNode.get("relatedScenes");
                if (relatedScenes.isArray()) {
                    for (JsonNode relatedScene : relatedScenes) {
                        if (relatedScene.isTextual()) {
                            graph.addEdge(new GraphEdge(id, relatedScene.asText(), "relatedTo"));
                        }
                    }
                }
            }

            // 添加对象关系
            if (sceneUnitNode.has("objects") && !sceneUnitNode.get("objects").isNull()) {
                JsonNode objects = sceneUnitNode.get("objects");
                if (objects.isArray()) {
                    for (JsonNode object : objects) {
                        if (object.isTextual()) {
                            graph.addEdge(new GraphEdge(id, object.asText(), "hasObject"));
                        }
                    }
                }
            }
        }
    }

    private void parseRoles(JsonNode rolesNode, Graph graph) {
        for (JsonNode roleNode : rolesNode) {
            String name = roleNode.has("name") ? roleNode.get("name").asText() : "Unnamed Role";
            String id = "ROLE_" + name; // 生成基于名称的ID

            GraphNode node = new GraphNode(id, name, "Role");
            graph.addNode(node);
        }
    }

    private void parseBusinessObjects(JsonNode businessObjectsNode, Graph graph) {
        for (JsonNode businessObjectNode : businessObjectsNode) {
            String name = businessObjectNode.has("name") ? businessObjectNode.get("name").asText() : "Unnamed BusinessObject";
            String id = "BO_" + name; // 生成基于名称的ID

            GraphNode node = new GraphNode(id, name, "BusinessObject");
            graph.addNode(node);
        }
    }

    private void parseInterfaces(JsonNode interfacesNode, Graph graph) {
        for (JsonNode interfaceNode : interfacesNode) {
            String name = interfaceNode.has("name") ? interfaceNode.get("name").asText() : "Unnamed Interface";
            String url = interfaceNode.has("url") ? interfaceNode.get("url").asText() : "";
            String protocol = interfaceNode.has("protocol") ? interfaceNode.get("protocol").asText() : "http";
            String id = "IF_" + name; // 生成基于名称的ID

            GraphNode node = new GraphNode(id, name, "Interface");
            node.addAttribute("url", url);
            node.addAttribute("protocol", protocol);
            graph.addNode(node);

            // 添加归属场景单元的关系
            if (interfaceNode.has("belongingSceneUnit") && !interfaceNode.get("belongingSceneUnit").isNull()) {
                String belongingSceneUnit = interfaceNode.get("belongingSceneUnit").asText();
                graph.addEdge(new GraphEdge(id, belongingSceneUnit, "belongsTo"));
            }
        }
    }
}