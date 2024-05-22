package com.sunsheen.mom.base.source.ddd.sceneunit;

import com.sunsheen.mom.base.source.ddd.page.PageId;
import com.sunsheen.mom.base.source.ddd.pagelogic.PageLogicId;
import com.sunsheen.mom.base.source.ddd.shared.Asset;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 场景单元 聚合根
 *
 * @author wangning 2024/05/17
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SceneUnit extends Asset {
    private SceneUnitId id;
    private Set<PageId> pageIds;
    private Set<PageLogicId> pageLogicIds;

    protected SceneUnit(SceneUnitId id, String code, String name, String description, String storagePath, String version, String createdBy, String createdIP) {
        super(code, name, description, storagePath, version, createdBy, createdIP);
        this.id = id;
    }
}
