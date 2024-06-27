package com.sunsheen.mom.base.source.pojo.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "resource_type")
public class ResourceType {
    @Id
    @Column(name = "id", nullable = false, length = 32)
    private String id;

    // 物质编码
    @Column(name = "code", length = 64)
    private String code;

    // 名称
    @Column(name = "name", length = 64)
    private String name;

    //子父级管理,可以扩张二级类型,三级类型
    @ManyToOne
    @JoinColumn(name = "parent")
    private ResourceType parent;
}
