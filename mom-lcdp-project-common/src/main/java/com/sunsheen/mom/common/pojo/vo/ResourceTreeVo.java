package com.sunsheen.mom.common.pojo.vo;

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

    private String industryId;

    private String industryName;

    private List<ResourceTreeVo> children;

    @Data
    public static class ResourceType {

        private String id;

        private String code;

        private String name;

        private ResourceType parent;
    }

}
