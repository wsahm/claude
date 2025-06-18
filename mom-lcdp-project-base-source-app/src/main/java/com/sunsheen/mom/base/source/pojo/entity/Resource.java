package com.sunsheen.mom.base.source.pojo.entity;

import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Comment;

@Data
@Entity
@Table(name = "mom_resource", uniqueConstraints = {@UniqueConstraint(columnNames = {"code", "version"})})
public class Resource {

	@Id
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	// 物质编码
	@Column(name = "code", length = 64)
	private String code;

	// 名称
	@Column(name = "name", length = 128)
	private String name;

	// 描述
	@Column(name = "description")
	private String description;

	// 存储路径
	@Column(name = "bucket", length = 128)
	private String bucket;

	// 文件名
	@Column(name = "file_name", length = 128)
	private String fileName;

	//类型
	@ManyToOne
	@JoinColumn(name = "resource_type")
	private ResourceType resourceType;

	// 版本
	@Column(name = "version", length = 64)
	private String version;

	// 图标
	@Column(name = "icon")
	private String icon;

	//所有者的id
	@Column(name = "creator", length = 32)
	private String creator;

	@Column(name = "update_time")
	private Long updateTime;

	@Column(name = "create_time")
	private Long createTime;

	@ManyToOne
	@JoinColumn(name = "industry")
	private Industry industry;

	@Comment("是否启用，Y启用，N停用")
	@Column(name = "enabled", columnDefinition = "varchar(8) default 'Y'")
	private String enabled;

	@Comment("构件类型")
	@Column(name = "type_component")
	private String typeComponent;

	@Comment("参数及返回值")
	@Column(name = "parameter_and_return")
	private String parameterAndReturn;

	@Comment("仅构件使用的双亲id")
	@Column(name = "component_parent_id")
	private String componentParentId;

	@Comment("仅页面构件使用的<何时使用>")
	@Column(name = "when_to_use")
	private String whenToUse;

	@Comment("资源来源")
	@Column(name = "origin", length = 16)
	private String origin = ResourceOriginEnums.WEB.getValue();

	@Comment("服务装配树")
	@Column(name = "service_tree")
	private String ServiceTree;
	//此字段不会加入数据库,此字段算是临时使用
	//表示父级的物质编码
	@Transient
	private String belong;

	@Transient
	private ObjectDataMetadata objectDataMetadata;
}
