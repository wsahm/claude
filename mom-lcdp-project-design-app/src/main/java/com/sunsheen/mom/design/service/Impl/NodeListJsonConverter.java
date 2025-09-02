package com.sunsheen.mom.design.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sunsheen.mom.design.pojo.dto.Node;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.List;

// 应用到所有 List<Node> 字段
@Converter(autoApply = true)
public class NodeListJsonConverter implements AttributeConverter<List<Node>, String> {

    // 映射器 单例的
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<Node> attribute) {
        // 转为JSON字符串存入数据库
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }

    @Override
    public List<Node> convertToEntityAttribute(String dbData) {
        // 数据库JSON字符串转为Java对象
        try {
            return objectMapper.readValue(dbData, new TypeReference<List<Node>>() {});
        } catch (Exception e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }
}
