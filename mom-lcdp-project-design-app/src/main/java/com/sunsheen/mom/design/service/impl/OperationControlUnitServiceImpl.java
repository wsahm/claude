package com.sunsheen.mom.design.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.pojo.entity.OperationControlViewUnit;
import com.sunsheen.mom.design.service.OperationControlUnitService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OperationControlUnitServiceImpl implements OperationControlUnitService {
    @Override
    public List<OperationControlViewUnit> getNameAndCode(String content) {
        List<OperationControlViewUnit> operationControlViewUnits = new ArrayList<>();

        ObjectMapper objectMapper = new ObjectMapper();

        // 解析字符串为JsonNode
        JsonNode rootNode = null;
        try {
            rootNode = objectMapper.readTree(content);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        // 获取nodes数组
        JsonNode nodesArray = rootNode.get("nodes");

        // 遍历nodes数组，提取每个node的name
        if (nodesArray != null && nodesArray.isArray()) {
            for (JsonNode node : nodesArray) {
                JsonNode nameNode = node.get("name");
                JsonNode codeNode = node.get("code");
                if (nameNode != null && nameNode.isTextual()) {
                    operationControlViewUnits.add(new OperationControlViewUnit(null,nameNode.asText(),codeNode.asText(),null));
                }
            }
        }
        return operationControlViewUnits;
    }

    @Override
    public List<String> getNodesName(String content){
        List<String> nodeNames = new ArrayList<>();

        ObjectMapper objectMapper = new ObjectMapper();

        // 解析字符串为JsonNode
        JsonNode rootNode = null;
        try {
            rootNode = objectMapper.readTree(content);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        // 获取nodes数组
        JsonNode nodesArray = rootNode.get("nodes");

        // 遍历nodes数组，提取每个node的name
        if (nodesArray != null && nodesArray.isArray()) {
            for (JsonNode node : nodesArray) {
                JsonNode nameNode = node.get("name");
                if (nameNode != null && nameNode.isTextual()) {
                    nodeNames.add(nameNode.asText());
                }
            }
        }

        return nodeNames;
    }
}
