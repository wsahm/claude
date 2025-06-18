package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Comment;

@Data
@Entity
@Table(name = "mom_hot_count")
public class HotCount {

	@Id
	@Comment("id")
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	@Comment("热门资源名")
	@Column(name = "name")
	private String name;

	@Comment("热门资源上传者")
	@Column(name = "creator")
	private String creator;

	@Comment("热门资源类型")
	@Column(name = "type")
	private String type;

	@Comment("热门资源下载量统计")
	@Column(name = "count")
	private Integer count;

	@Transient
	private Integer rank;
}
