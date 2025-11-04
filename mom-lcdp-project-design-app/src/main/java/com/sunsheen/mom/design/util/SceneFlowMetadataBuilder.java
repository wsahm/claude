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

                sceneFlowMetadata.getNodes().put(node.get("code").asText(),scNode);
            });

            // 添加line
            edges.forEach(edge->{
                SceneFlowMetadata.Line line = new SceneFlowMetadata.Line();
                SceneFlowMetadata.Point from = new SceneFlowMetadata.Point();
                SceneFlowMetadata.Point to = new SceneFlowMetadata.Point();

                from.setCell(edge.get("source").asText());
                from.setPort("right");
                to.setCell(edge.get("target").asText());
                to.setPort("left");

                line.setFrom(from);
                line.setTo(to);
                line.setLabel(edge.get("name").asText());

                sceneFlowMetadata.getLines().put(edge.get("code").asText(),line);
            });

            return sceneFlowMetadata;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
