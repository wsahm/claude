package com.sunsheen.mom.base.source.pojo.entity;

import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Comment;

@Data
@Entity
@Table(name = "mom_resource_review")
public class ResourceReview {

	public final static String STATE_APPLY = "待审核";
	public final static String STATE_AGREE = "通过";
	public final static String STATE_REFUSE = "拒绝";

	/**
	 * ID
	 */
	@Id
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	/**
	 * 文件名
	 */
	@Column(name = "file_name", length = 128)
	private String fileName;

	/**
	 * 文件名
	 */
	@Column(name = "name", length = 128)
	private String name;

	/**
	 * 类型
	 */
	@ManyToOne
	@JoinColumn(name = "type")
	private ResourceType type;

	/**
	 * 存储在哪个文件桶内
	 */
	@Column(name = "bucket", length = 128)
	private String bucket;

	/**
	 * 状态
	 */
	@Column(name = "state", length = 128)
	private String state;

	/**
	 * 上传者
	 */
	@Column(name = "creator", length = 32)
	private String creator;

	/**
	 * 审批者
	 */
	@Column(name = "approver", length = 32)
	private String approver;

	/**
	 * 审批时间
	 */
	@Column(name = "approve_time")
	private Long approveTime;

	/**
	 * 上传时间
	 */
	@Column(name = "create_time")
	private Long createTime;

	/**
	 * 更新时间
	 */
	@Column(name = "update_time")
	private Long updateTime;

	@Comment("资源来源")
	@Column(name = "origin", length = 16)
	private String origin = ResourceOriginEnums.WEB.getValue();

}
