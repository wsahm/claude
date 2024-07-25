package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.Comment;

@Data
@Entity
@Table(name = "industry")
public class Industry {

	@Id
	@Comment("id")
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	@Comment("行业名")
	@Column(name = "industry_name", length = 32)
	private String industryName;

}
