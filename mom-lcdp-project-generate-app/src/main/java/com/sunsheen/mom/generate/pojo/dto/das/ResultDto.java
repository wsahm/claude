package com.sunsheen.mom.generate.pojo.dto.das;

import lombok.Data;

import java.util.Collection;

@Data
public class ResultDto implements java.io.Serializable {

    private static final long serialVersionUID = 2441686367868020367L;
    private int code;
    private Collection<?> data;
    private int count;

}
