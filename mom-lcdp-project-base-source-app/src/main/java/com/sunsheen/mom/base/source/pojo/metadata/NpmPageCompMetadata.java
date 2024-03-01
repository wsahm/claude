package com.sunsheen.mom.base.source.pojo.metadata;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 页面组件文件格式定义
 */
@Data
@AllArgsConstructor
public class NpmPageCompMetadata {
    private String name;
    private String code;
    private String url;
    private String npmCodeUrl;
    private List<PageCompMetadata> children;
}
