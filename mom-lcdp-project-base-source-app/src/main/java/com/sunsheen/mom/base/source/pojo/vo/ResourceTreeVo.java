package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import lombok.Data;

import java.util.List;

@Data
public class ResourceTreeVo {

    private String id;

    private String code;

    private String name;

    private ResourceType type;

    private int count;

    private List<ResourceTreeVo> children;

}
