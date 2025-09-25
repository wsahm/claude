package com.sunsheen.mom.design.pojo.dto.parse;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DataItemDto {
    @JsonProperty("name")
    private String name;
    private String type;
    private String format;
    private String comment;
    private String multiple;
}
