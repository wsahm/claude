package com.sunsheen.mom.base.source.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "mom_reference", uniqueConstraints = {
		@UniqueConstraint(columnNames = {"resource", "parent"})
})
public class Reference {

	@Id
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	@Comment("资源标识")
	@ManyToOne
	@JoinColumn(name = "resource", nullable = false)
	private Resource resource;

	@Comment("资源父级标识")
	@ManyToOne
	@JoinColumn(name = "parent")
	private Resource parent;
}
