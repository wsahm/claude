package com.sunsheen.mom.design.pojo.dto.ErDiagram;

import lombok.Data;

@Data
public class Relationship {
    Integer id;
    String name;
    Integer endFieldId;
    Integer endTableId;
    Integer startFieldId;
    Integer startTableId;
    String cardinality;
    String deleteConstraint;
    String updateConstraint;
}
