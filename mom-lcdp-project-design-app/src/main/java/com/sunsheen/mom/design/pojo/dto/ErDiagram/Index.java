package com.sunsheen.mom.design.pojo.dto.ErDiagram;

import lombok.Data;

import java.util.List;

@Data
public class Index {
    Integer id;
    String name;
    List<String> fields;
    Boolean unique;
}
