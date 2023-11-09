package com.sunsheen.mom.generate.pojo.metadata;

import com.sunsheen.mom.generate.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.component.PageFlowCompMetadata;
import lombok.Data;

import java.util.HashMap;
import java.util.List;

/**
 * 页面逻辑流文件格式定义
 */

@Data
public class PageFlowMetadata extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, BaseMetadata.Source> {

    public List<PageFlowCompMetadata> component;

    public static class Source extends BaseMetadata.Source {

    }
}
