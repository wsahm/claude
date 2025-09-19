package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class InputOutputParseDto {
    private List<String> input;
    private String subActivity;
    private List<String> output;
}
