package com.sunsheen.mom.generate.pojo;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.util.List;

@Data
public class BasePageMetadata extends BaseMetaMetadata {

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
