package com.sunsheen.mom.generate.pojo;

import com.sunsheen.mom.generate.pojo.base.BaseMetadata;
import lombok.Data;

import java.util.List;

/**
 * 页面逻辑流文件格式定义
 */

@Data
public class PageFlowMetadata extends BaseMetadata<PageFlowMetadata.Reference, BaseMetadata.Source> {


    @Data
    public static class Reference extends BaseMetadata.Reference {

        /**
         * 页面与虚服务绑定关系
         */
        private List<Service> service;
    }

    @Data
    public static class Service {

        /**
         * 虚服务文件的索引信息
         */
        public String serviceCode;

    }

}
