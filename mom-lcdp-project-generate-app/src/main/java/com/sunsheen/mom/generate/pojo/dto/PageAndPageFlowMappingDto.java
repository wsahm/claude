package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

@Data
public class PageAndPageFlowMappingDto {

    /**
     * 基于工程目录的页面地址【页面的fullPath】
     */
    private String pagePath;

    /**
     * 基于工程目录的页面逻辑流地址【页面的fullPath】
     */
    private String pageFlowPath;

}
