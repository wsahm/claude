package com.sunsheen.mom.base.source.pojo.entity;

import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "mom_resource_component")
public class ResourceComponent {

	@Id
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	// 名称
	@Column(name = "name", length = 128)
	private String name;

	// 描述
	@Column(name = "description", length = 500)
	private String description;

	// resource_id
	@Column(name = "resource_id", length = 128)
	private String resourceId;

	// 类型 0~页面逻辑构件；1~服务服务装配构件；2~页面渲染构件；
	@Column(name = "type", length = 128)
	private String type;

	@Column(name = "create_time")
	private Long createTime;

	@PrePersist
	public void prePersist(){
		if (createTime==null) this.createTime = System.currentTimeMillis();
	}

	public ResourceComponent(String name, String resourceId, String type) {
		this.name = name;
		this.resourceId = resourceId;
		this.type = type;
	}
}