package com.sunsheen.mom.base.source.ddd.page;

import com.sunsheen.mom.base.source.ddd.shared.Asset;
import lombok.*;

/**
 * 页面 聚合根
 *
 * @author wangning 2024/05/17
 */
@Setter(AccessLevel.PACKAGE)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(callSuper = true)
public class Page extends Asset {
    private PageId id;

    public Page(PageId id, String code, String name, String description, String storagePath, String version, String createdBy, String createdIP) {
        super(code, name, description, storagePath, version, createdBy, createdIP);
        setId(id);
    }
}
