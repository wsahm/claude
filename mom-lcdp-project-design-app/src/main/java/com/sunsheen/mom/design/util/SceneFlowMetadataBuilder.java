package com.sunsheen.mom.design.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.common.pojo.metadata.SceneFlowMetadata;
import com.sunsheen.mom.design.constants.PageDesignConstant;
import com.sunsheen.mom.design.pojo.enums.PmNodeTypeEnums;

import java.util.HashMap;
import java.util.Map;


public class SceneFlowMetadataBuilder {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    public static SceneFlowMetadata parseAndGenerateSceneFlowMetadata(String sourceData){
        try {
            SceneFlowMetadata sceneFlowMetadata = new SceneFlowMetadata();
            JsonNode root = objectMapper.readTree(sourceData);
            JsonNode nodes = root.get("nodes");
            JsonNode edges = root.get("edges");
            Map<String,SceneFlowMetadata.Node> nodeMap = new HashMap<>();

            // 添加node
            nodes.forEach(node->{
                SceneFlowMetadata.Node scNode = new SceneFlowMetadata.Node();
                if (node.get("type").asText().equals(PageDesignConstant.START_NODE_TYPE)){
                    scNode.setNodeType(PmNodeTypeEnums.START.getSceneFlowNodeType());
                } else if(node.get("type").asText().equals(PageDesignConstant.END_NODE_TYPE)) {
                    scNode.setNodeType(PmNodeTypeEnums.END.getSceneFlowNodeType());
                }else {
                    scNode.setNodeType(PmNodeTypeEnums.TASK.getSceneFlowNodeType());
                }

                SceneFlowMetadata.Parameter parameter = new SceneFlowMetadata.Parameter();
                Map<String, Object> objectObjectHashMap = new HashMap<>();
                objectObjectHashMap.put("open",false);
                parameter.setContextMenu(objectObjectHashMap);
                parameter.setCode(node.get("code").asText());
                parameter.setName(node.get("name").asText());
                scNode.setData(parameter);

                SceneFlowMetadata.Position position = new SceneFlowMetadata.Position();
                position.setX(node.get("x").asInt());
                position.setY(node.get("y").asInt());
                scNode.setPosition(position);

                // 保留一份图元code映射，以便添加图元间的场景单元
                nodeMap.put(scNode.getData().getCode(),scNode);

                sceneFlowMetadata.getNodes().put(node.get("code").asText(),scNode);
            });

            // 添加line
            edges.forEach(edge->{
                // 两条连线，中间是场景单元
                SceneFlowMetadata.Line line1 = new SceneFlowMetadata.Line();
                SceneFlowMetadata.Line line2 = new SceneFlowMetadata.Line();

                SceneFlowMetadata.Point line1From = new SceneFlowMetadata.Point();
                SceneFlowMetadata.Point line1To = new SceneFlowMetadata.Point();
                SceneFlowMetadata.Point line2From = new SceneFlowMetadata.Point();
                SceneFlowMetadata.Point line2To = new SceneFlowMetadata.Point();

                line1From.setCell(edge.get("source").asText());
                line1From.setPort("right");
                line2To.setCell(edge.get("target").asText());
                line2To.setPort("left");

                // 添加场景单元 node
                SceneFlowMetadata.Node fromNode = nodeMap.get(line1From.getCell());
                SceneFlowMetadata.Node toNode = nodeMap.get(line2To.getCell());
                SceneFlowMetadata.Node scuNode = addSceneUnitNode(fromNode, toNode, edge.get("name").asText(), sceneFlowMetadata);

                line1To.setCell(scuNode.getData().getCode());
                line1To.setPort("left");
                line2From.setCell(scuNode.getData().getCode());
                line2From.setPort("right");

                line1.setFrom(line1From);
                line1.setTo(line1To);
                line2.setFrom(line2From);
                line2.setTo(line2To);

                sceneFlowMetadata.getLines().put(edge.get("code").asText()+"-1",line1);
                sceneFlowMetadata.getLines().put(edge.get("code").asText()+"-2",line2);
            });

            return sceneFlowMetadata;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private static SceneFlowMetadata.Node addSceneUnitNode(SceneFlowMetadata.Node fromNode, SceneFlowMetadata.Node toNode, String name, SceneFlowMetadata sceneFlowMetadata) {
        SceneFlowMetadata.Node scuNode = new SceneFlowMetadata.Node();
        SceneFlowMetadata.Parameter parameter = new SceneFlowMetadata.Parameter();

        Map<String, Object> objectObjectHashMap = new HashMap<>();
        objectObjectHashMap.put("open",false);
        parameter.setContextMenu(objectObjectHashMap);
        parameter.setCode(fromNode.getData().getCode()+toNode.getData().getCode());
        parameter.setName(name);

        scuNode.setData(parameter);
        scuNode.setNodeType("unit-node");

        // 位置
        SceneFlowMetadata.Position position = new SceneFlowMetadata.Position();
        position.setX((fromNode.getPosition().getX()+toNode.getPosition().getX())/2);
        position.setY((fromNode.getPosition().getY()+toNode.getPosition().getY())/2);
        scuNode.setPosition(position);

        sceneFlowMetadata.getNodes().put(parameter.getCode(),scuNode);
        return scuNode;
    }


}
