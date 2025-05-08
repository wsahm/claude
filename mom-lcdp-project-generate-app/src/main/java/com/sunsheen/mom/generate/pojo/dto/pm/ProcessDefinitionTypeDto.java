package com.sunsheen.mom.generate.pojo.dto.pm;

import lombok.Data;

import java.io.Serializable;

@Data
public class ProcessDefinitionTypeDto  implements Serializable {
    private static final long serialVersionUID = -6041921017237339109L;
    private String id;
    private String text;
    private String belongto;
    private Integer grade;
    private Integer sequence;
    private String iconcls;
    private Integer count;
    private String memo;
}
