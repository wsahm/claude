package com.sunsheen.mom.${package-name}.pojo.query;

import lombok.Data;

import java.util.Map;

@Data
public class QueryTableData {
    private String id;
    private Map<String, Object> tree;
}
