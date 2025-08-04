package com.sunsheen.mom.base.source.pojo.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.hibernate.annotations.Comment;

import com.sunsheen.jfids.das.spring.common.utils.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Data
@Entity
@Table(name = "mom_resource", uniqueConstraints = { @UniqueConstraint(columnNames = { "code", "version" }) })
public class Resource {

	@Id
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	// 物质编码
	@Column(name = "code", length = 128)
	private String code;

	// 名称
	@Column(name = "name", length = 128)
	private String name;

	// 描述
	@Column(name = "description", length = 500)
	private String description;

	// 存储路径
	@Column(name = "bucket", length = 128)
	private String bucket;

	// 文件名
	@Column(name = "file_name", length = 128)
	private String fileName;

	// mrc的json
	@Column(name = "mrc_json", length = 128)
	private String mrcJson;

	// mrc的模式id
	@Column(name = "model_id", length = 128)
	private String modelId;

	// mrc的领域id
	@Column(name = "field_id", length = 128)
	private String fieldId;

	// 类型
	@ManyToOne
	@JoinColumn(name = "resource_type")
	private ResourceType resourceType;

	// 版本
	@Column(name = "version", length = 64)
	private String version;

	// 图标
	@Column(name = "icon")
	private String icon;

	// 所有者的id
	@Column(name = "creator", length = 32)
	private String creator;

	@Column(name = "update_time")
	private Long updateTime;

	@Column(name = "create_time")
	private Long createTime;

	@Column(name = "domain_code")
	private String domainCode;

	@ManyToOne
	@JoinColumn(name = "industry")
	private Industry industry;

	@Comment("是否启用，Y启用，N停用")
	@Column(name = "enabled", columnDefinition = "varchar(8) default 'Y'")
	private String enabled;

	@Comment("扩展字段")
	@Column(name = "attachments", length = 2000)
	private String attachmentsValue;

	@Comment("资源来源")
	@Column(name = "origin", length = 16)
	private String origin = ResourceOriginEnums.WEB.getValue();

	// 此字段不会加入数据库,此字段算是临时使用
	// 表示父级的物质编码
	@Transient
	private String belong;

	@Transient
	private Map<String, Object> attachments;

	@Transient
	private ObjectDataMetadata objectDataMetadata;

	public String getAttachmentsValue() {
		return JSONUtil.toJsonStr(getAttachments());
	}

	public Map<String, Object> getAttachments() {
		if (Objects.nonNull(attachments)) {
			return attachments;
		}
		if (StrUtil.isNotEmpty(attachmentsValue)) {
			attachments = JSONUtil.toMap(attachmentsValue);
			return attachments;
		}
		return new HashMap<>();
	}

	public void setAttachments(Map<String, Object> attachments) {
		this.attachments = attachments == null ? new HashMap<>() : attachments;
	}

	public void setAttachment(String key, String value) {
		if (attachments == null) {
			attachments = getAttachments();
		}
		attachments.put(key, value);
	}

	public void setAttachmentIfAbsent(String key, String value) {
		if (attachments == null) {
			attachments = getAttachments();
		}
		if (!attachments.containsKey(key)) {
			attachments.put(key, value);
		}
	}

	public void addAttachments(Map<String, String> attachments) {
		if (attachments == null) {
			return;
		}
		if (this.attachments == null) {
			this.attachments = getAttachments();
		}
		this.attachments.putAll(attachments);
	}

	public void addAttachmentsIfAbsent(Map<String, String> attachments) {
		if (attachments == null) {
			return;
		}
		for (Map.Entry<String, String> entry : attachments.entrySet()) {
			setAttachmentIfAbsent(entry.getKey(), entry.getValue());
		}
	}

	public Object getAttachment(String key) {
		return getAttachments().get(key);
	}

//	@Comment("构件类型")
//	@Column(name = "type_component")
//	private String typeComponent;

//	@Comment("参数及返回值")
//	@Column(name = "parameter_and_return")
//	private String parameterAndReturn;

//	@Comment("仅构件使用的双亲id")
//	@Column(name = "component_parent_id")
//	private String componentParentId;

//	@Comment("仅页面构件使用的<何时使用>")
//	@Column(name = "when_to_use")
//	private String whenToUse;

//	@Comment("服务装配树")
//	@Column(name = "service_tree")
//	private String ServiceTree;
}
