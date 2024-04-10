package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class PageComponentDto {

    private String code;

    private String component;

    private MultipartFile img;

    private List<String> pageFlows;

}
