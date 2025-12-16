package com.sunsheen.mom.generate.pojo.entity;

import cn.hutool.core.util.IdUtil;
import jakarta.persistence.*;
import lombok.Data;

/**
 * 企业项目集
 */
@Data
@Entity
@Table(name = "mom_enterprise_project_set")
public class EnterpriseProjectSetEntity {
    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "parent", length = 32)
    private String parent;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = IdUtil.getSnowflakeNextIdStr();
        }
    }
}