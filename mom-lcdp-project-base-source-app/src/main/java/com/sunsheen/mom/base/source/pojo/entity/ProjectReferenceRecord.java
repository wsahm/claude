package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "mom_project_reference_record")
public class ProjectReferenceRecord {
    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;
    /**
     * 项目名称
     */
    @Column(name = "project_name", length = 32)
    private String projectName;
    /**
     * 资源id
     */
    @ManyToOne
    @JoinColumn(name = "resource_id", nullable = false)
    private Resource resource;
    /**
     * 引用的资源code
     */
    @Column(name = "ref_code")
    private String refCode;
    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private String createTime;
}
