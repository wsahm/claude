package com.sunsheen.mom.generate.pojo.dto.pm;

import lombok.Data;

import java.util.Map;

@Data
public class ProcessDefinitionDto {
    private String code;
    private String content;
    private String createtime;
    private String creator;
    private String creatorname;
    private String description;
    private String id;
    private String instanceid;
    private String name;
    private Map<Object, Object> params;
    private String parentid;
    private Integer state;
    private Boolean temporary;
    private String type;
    private String uniquekey;
    private Integer version;
}
