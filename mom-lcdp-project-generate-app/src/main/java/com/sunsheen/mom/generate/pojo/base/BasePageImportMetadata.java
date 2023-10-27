package com.sunsheen.mom.generate.pojo.base;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.util.List;

/**
 * 页面和页面逻辑流的import中的共同属性
 */
@Data
public class BasePageImportMetadata {

    /**
     * 页面与虚服务绑定关系
     */
    @JSONField(name = "virtual_services")
    private List<VirtualService> virtualServices;


    @Data
    public static class VirtualService {

        @JSONField(name = "virtual_service_index")
        public String virtualServiceIndex;
    }

}
