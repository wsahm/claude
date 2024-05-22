package com.sunsheen.mom.base.source.ddd.domain;

import com.sunsheen.mom.base.source.ddd.shared.Asset;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * 业务域 聚合根
 *
 * @author wangning 2024/05/17
 */
@Getter
@Setter(AccessLevel.PROTECTED)
public class Domain extends Asset {
    private DomainId id;

    protected Domain(DomainId id, String code, String name, String description, String storagePath, String version, String createdBy, String createdIP) {
        super(code, name, description, storagePath, version, createdBy, createdIP);
        setId(id);
    }
}
