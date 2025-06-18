package com.sunsheen.mom.base.source.pojo.entity;

import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Comment;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Data
@Entity
@Table(name = "mom_business_component")
public class BusinessComponent {

	@Id
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	@Column(name = "type", length = 32)
	private String type;

	@Column(name = "name", length = 32)
	private String name;

	@Column(name = "code", length = 32)
	private String code;

	@Column(name = "com_function", length = 64)
	private String comFunction;

	@Column(name = "operated_data", length = 32)
	private String operatedData;

	@Column(name = "com_context", length = 64)
	private String comContext;

	@Column(name = "update_time")
	private Long updateTime;

	@Column(name = "create_time")
	private Long createTime;

	@Column(name = "version")
	private String version;

	@Comment("资源来源")
	@Column(name = "origin", length = 16)
	private String origin = ResourceOriginEnums.WEB.getValue();

	@Transient
	private String download;



}
