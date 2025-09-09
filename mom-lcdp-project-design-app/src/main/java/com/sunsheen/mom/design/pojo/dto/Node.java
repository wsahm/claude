package com.sunsheen.mom.design.pojo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.*;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.ALWAYS) // 忽略为null的字段
public class Node {
    private String code;
    private String name;
    private Map<String, Object> attachments = new HashMap<>();
    private String id;
    private List<Node> children = new ArrayList<>();
}
