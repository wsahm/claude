package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

@Data
@Entity
@Table(name = "mom_component_group")
@NoArgsConstructor
@AllArgsConstructor
public class ComponentGroup {

	@Id
	@Comment("id")
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	@Comment("组名")
	@Column(name = "name")
	private String name;

	@Comment("构件父级组的id")
	@Column(name = "pid")
	private String pid;

	@Comment("判断是哪种构件类型")
	@Column(name = "type")
	private String type;

	public ComponentGroup(ComponentGroup c) {
		id = c.getId();
		name = c.getName();
		pid = c.getPid();
		type = c.getType();
	}
}
