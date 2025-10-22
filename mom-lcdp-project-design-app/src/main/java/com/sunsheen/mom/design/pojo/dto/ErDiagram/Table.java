package com.sunsheen.mom.design.pojo.dto.ErDiagram;

import lombok.Data;

import java.util.List;

@Data
public class Table {
    Integer id;
    Double x;
    Double y;
    Integer key;
    String name;
    String color;
    String comment;
    List<Field> fields;
    List<Index> indices;
}
