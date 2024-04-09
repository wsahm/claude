package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

import java.io.File;
import java.util.List;

@Data
public class PageComponentDto {

    private String code;

    private String component;

    private File img;

    private List<String> pageFlows;

}
