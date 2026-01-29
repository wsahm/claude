package com.sunsheen.mom.design.util;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.*;

/**
 * JSON差异比较工具类
 */
public class JsonDiffUtil {
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 比较两个JSON字符串的差异
     * @param oldJson 旧JSON字符串
     * @param newJson 新JSON字符串
     * @return 包含差异信息的字符串
     */
    public static String compareJson(String oldJson, String newJson) {
        try {
            JsonNode oldNode = objectMapper.readTree(oldJson);
            JsonNode newNode = objectMapper.readTree(newJson);
            
            List<String> differences = new ArrayList<>();
            compareNodes("", oldNode, newNode, differences);
            
            if (differences.isEmpty()) {
                return "两个.data文件内容完全相同";
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append("发现 ").append(differences.size()).append(" 处差异:\n");
                for (int i = 0; i < differences.size(); i++) {
                    sb.append((i + 1)).append(". ").append(differences.get(i)).append("\n");
                }
                sb.append("是否进行刷新？\n");
                return sb.toString();
            }
        } catch (JsonProcessingException e) {
            return "JSON格式错误: " + e.getMessage();
        }
    }
    
    /**
     * 递归比较两个JSON节点
     */
    private static void compareNodes(String path, JsonNode oldNode, JsonNode newNode, List<String> differences) {
        if (oldNode == null && newNode == null) {
            return;
        }
        
        if (oldNode == null) {
            differences.add("内容 '" + path + "' 在原.data文件中不存在，新值为: " + newNode);
            return;
        }
        
        if (newNode == null) {
            differences.add("内容 '" + path + "' 在新.data文件中不存在，原值为: " + oldNode);
            return;
        }
        
        if (oldNode.isObject() && newNode.isObject()) {
            compareObjects(path, oldNode, newNode, differences);
        } else if (oldNode.isArray() && newNode.isArray()) {
            compareArrays(path, oldNode, newNode, differences);
        } else {
            // 简单值比较
            if (!oldNode.equals(newNode)) {
                differences.add("内容 '" + path + "' 的值发生变化: [" + oldNode + "] -> [" + newNode + "]");
            }
        }
    }
    
    /**
     * 比较两个JSON对象
     */
    private static void compareObjects(String path, JsonNode oldNode, JsonNode newNode, List<String> differences) {
        Set<String> allFields = new HashSet<>();
        oldNode.fieldNames().forEachRemaining(allFields::add);
        newNode.fieldNames().forEachRemaining(allFields::add);
        
        for (String field : allFields) {
            String currentPath = path.isEmpty() ? field : path + "." + field;
            JsonNode oldChild = oldNode.has(field) ? oldNode.get(field) : null;
            JsonNode newChild = newNode.has(field) ? newNode.get(field) : null;
            compareNodes(currentPath, oldChild, newChild, differences);
        }
    }
    
    /**
     * 比较两个JSON数组
     */
    private static void compareArrays(String path, JsonNode oldNode, JsonNode newNode, List<String> differences) {
        int maxLen = Math.max(oldNode.size(), newNode.size());
        
        for (int i = 0; i < maxLen; i++) {
            String currentPath = path.isEmpty() ? "[" + i + "]" : path + "[" + i + "]";
            JsonNode oldChild = i < oldNode.size() ? oldNode.get(i) : null;
            JsonNode newChild = i < newNode.size() ? newNode.get(i) : null;
            compareNodes(currentPath, oldChild, newChild, differences);
        }
    }
}