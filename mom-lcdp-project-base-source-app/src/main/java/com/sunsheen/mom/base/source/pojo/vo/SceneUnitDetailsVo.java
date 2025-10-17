package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author wanfulin
 * @date 2024.7.26
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SceneUnitDetailsVo {

	private String id;

	// 场景编码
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

	private Map<String, Object> mainBizObject;

	private String uploader;

	private List<Resource> pages;

	private ObjectData objectData;
	/**
	 * 页面逻辑流
	 */
	private List<Resource> pageFlows;
    /**
     * 服务装配
     */
    private List<Resource> serviceAssemblies;
}
