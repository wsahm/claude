package com.sunsheen.mom.base.source.ddd.pagelogic;

import com.sunsheen.mom.base.source.ddd.page.PageId;
import com.sunsheen.mom.base.source.ddd.shared.Asset;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 页面逻辑流 聚合根
 *
 * @author wangning 2024/05/17
 */
@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PageLogic extends Asset {
    private PageLogicId id;
    private List<PageId> pageIds;

    protected PageLogic(PageLogicId id, String code, String name, String description, String storagePath, String version, String createdBy, String createdIP) {
        super(code, name, description, storagePath, version, createdBy, createdIP);
        this.id = id;
    }
}
