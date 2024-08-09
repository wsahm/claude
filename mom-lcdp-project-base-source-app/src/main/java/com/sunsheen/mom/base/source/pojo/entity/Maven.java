package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "maven")
public class Maven {

    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;

    @Column(name = "original", length = 64)
    private String original;

    @Column(name = "group_id", length = 128)
    @NotNull
    private String groupId;

    @Column(name = "artifact_id", length = 128)
    @NotNull
    private String artifactId;

    @Column(name = "description")
    private String description;

    @Column(name = "version", length = 64)
    @NotNull
    private String version;

    @Column(name = "creator", length = 32)
    private String creator;

    @Column(name = "create_time")
    private Long createTime;

    @Column(name = "update_time")
    private Long updateTime;

}
