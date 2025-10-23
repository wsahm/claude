package com.sunsheen.mom.design.pojo.dto.ErDiagram;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class Field {
    Integer id;
    String name;
    String type;
    String size;
    String comment;
    String check;
    @JsonProperty("default")
    String defaultValue;
    Boolean unique;
    List<String> values;
    Boolean notNull;
    Boolean primary;
    Boolean increment;
}
