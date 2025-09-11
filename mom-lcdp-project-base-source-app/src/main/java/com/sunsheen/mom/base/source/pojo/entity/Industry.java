package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mom_industry")
public class Industry {

	@Id
	@Comment("id")
	@Column(name = "id", nullable = false, length = 32)
	private String id;

	@Comment("行业名")
	@Column(name = "industry_name", length = 32)
	private String industryName;

    @Comment("父级")
    @ManyToOne
    @JoinColumn(name = "parent")
    private Industry parent;

    public Industry(String id, String industryName, String parentId) {
        this.id = id;
        this.industryName = industryName;
        Industry industry = new Industry();
        industry.setId(parentId);
        this.parent = industry;
    }

    public Industry(String id, String industryName) {
        this.id = id;
        this.industryName = industryName;
    }
}
