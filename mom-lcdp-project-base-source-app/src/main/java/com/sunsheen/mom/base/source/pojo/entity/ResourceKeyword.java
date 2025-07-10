package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "mom_resource_keyword")
public class ResourceKeyword {

	@Id
	@Column(name = "id", nullable = false, length = 32)
	private String id;
	/**
	 * 构件
	 */
	@ManyToOne
	@JoinColumn(name = "resource_id")
	private Resource resource;
	/**
	 * 关键字
	 */
	@Column(name = "keyword", length = 2000)
	private String keyword;
	/**
	 * 构件类型
	 */
	@ManyToOne
	@JoinColumn(name = "type_id")
	private ResourceType resourceType;
}
