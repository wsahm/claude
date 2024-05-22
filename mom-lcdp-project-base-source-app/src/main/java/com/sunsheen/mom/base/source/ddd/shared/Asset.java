package com.sunsheen.mom.base.source.ddd.shared;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * 基础资源库管理的所有构件的基类
 *
 * @author wangning 2024/05/17
 */
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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
    @Setter(AccessLevel.PRIVATE)
    private Instant createdAt;
    @Setter(AccessLevel.PRIVATE)
    private String createdBy;
    @Setter(AccessLevel.PRIVATE)
    private String createdIP;
    private Instant updatedAt;
    private String updatedBy;
    private String updatedIP;

    protected Asset(String code, String name, String description, String storagePath, String version, String createdBy, String createdIP) {
        setCode(code);
        setName(name);
        setDescription(description);
        setStoragePath(storagePath);
        setVersion(version);
        setCreatedBy(createdBy);
        setCreatedAt(Instant.now().truncatedTo(ChronoUnit.MILLIS));
        setCreatedIP(createdIP);
    }
}
