package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.common.pojo.metadata.object.DataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.RoleMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wanfulin
 * @date 2024.7.29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObjectDataVo {

	private String id;

	// 编码
	private String code;

	// 名称
	private String name;

	// 描述
	private String description;

	// 存储路径
	private String bucket;

	// 文件名
	private String fileName;

	//类型
	private ResourceType resourceType;

	// 版本
	private String version;

	// 图标
	private String icon;

	//所有者的id
	private String creator;

	private Long updateTime;

	private Long createTime;

	private Industry industry;

	private String belong;

	private String uploader;

	private ObjectData objectData;

	private String bind;

}
