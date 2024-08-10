package com.sunsheen.mom.common.pojo.vo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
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
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResourceType {

        private String id;

        private String code;

        private String name;

        private ResourceType parent;
    }

}
