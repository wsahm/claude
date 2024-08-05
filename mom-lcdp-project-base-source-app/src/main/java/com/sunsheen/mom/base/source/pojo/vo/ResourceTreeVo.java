package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import lombok.Data;

import java.util.List;

@Data
public class ResourceTreeVo {

    private String id;

    private String code;

    private String name;

    private ResourceType type;

    private String version;

    private int count;

    private Industry industry;

    private List<ResourceTreeVo> children;

    @Data
    public static class ResourceType {

        private String id;

        private String code;

        private String name;

        private ResourceType parent;
    }

}
