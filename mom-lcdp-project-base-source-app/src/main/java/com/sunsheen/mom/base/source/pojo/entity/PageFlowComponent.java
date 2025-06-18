package com.sunsheen.mom.base.source.pojo.entity;

import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Comment;

import java.util.List;

/**
 * @author wanfulin
 * @date 2024.10.17
 */
@Data
@Entity
@Table(name = "mom_page_flow_component")
public class PageFlowComponent {

	@Id
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	@Column(name = "type", length = 32)
	private String type;

	@Column(name = "title", length = 64)
	private String title;

	@Column(name = "keyy", length = 64)
	private String key;

	@Column(name = "code", length = 64)
	private String code;

	@Column(name = "label", length = 64)
	private String label;

	@Column(name = "explains", length = 64)
	private String explain;

	@Column(name = "parent_id", length = 32)
	private String parentId;

	@Column(name = "use_type")
	private Integer useType;

	@Column(name = "arguments", length = 8191)
	private String arguments;

	@Column(name = "update_time", length = 16)
	private String updateTime;

	@Comment("资源来源")
	@Column(name = "origin", length = 16)
	private String origin = ResourceOriginEnums.WEB.getValue();

	@Transient
	private List<PageFlowComponent> children;
}
