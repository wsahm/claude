package com.sunsheen.mom.base.source.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class ComponentTreeVo {

	private String id;

	private String name;

    private String version;

	private Integer num;

	private Integer componentCount;

	private Boolean isLeaf;

	private String parentId;

	private ResourceTreeVo.ResourceType resourceType;

	private List<ComponentTreeVo> children;

	private String ext;

}
