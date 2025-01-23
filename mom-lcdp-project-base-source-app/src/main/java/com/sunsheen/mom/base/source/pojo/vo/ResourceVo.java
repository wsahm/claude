package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import lombok.Data;

@Data
public class ResourceVo {


	private String id;


	private String code;


	private String name;


	private String description;


	private String bucket;


	private String fileName;

	//类型

	private ResourceType resourceType;


	private String version;


	private String icon;


	private String creator;


	private Long updateTime;


	private Long createTime;


	private Industry industry;

	private String enabled;


	private String typeComponent;


	private String parameterAndReturn;


	private String componentParentId;


	private String whenToUse;

	private String origin = ResourceOriginEnums.WEB.getValue();
}