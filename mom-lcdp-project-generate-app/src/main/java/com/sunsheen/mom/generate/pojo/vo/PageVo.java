package com.sunsheen.mom.generate.pojo.vo;

import lombok.Data;

/**
 * 页面信息
 */
@Data
public class PageVo {
    /**
     * 页面物质编码
     */
    private String code;
    /**
     * 页面名称
     */
    private String name;
    /**
     * 页面访问路径
     */
    private String url;
}
