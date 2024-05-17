package com.sunsheen.mom.base.source.domain;

import lombok.Data;

import java.time.Instant;

@Data
public abstract class Asset {
    // 物质编码
    private String code;
    // 名称
    private String name;
    // 描述
    private String description;
    // 存储路径
    private String storagePath;
    // 版本
    private String version;
    private Instant createdAt;
    private String creatorId;
    private String createdIP;
    private Instant updatedAt;
    private String updaterId;
    private String updatedIP;
}
