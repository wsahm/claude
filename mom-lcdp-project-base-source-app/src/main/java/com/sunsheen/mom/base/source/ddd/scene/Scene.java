package com.sunsheen.mom.base.source.ddd.scene;

import com.sunsheen.mom.base.source.ddd.domain.DomainId;
import com.sunsheen.mom.base.source.ddd.page.Page;
import com.sunsheen.mom.base.source.ddd.sceneunit.SceneUnit;
import com.sunsheen.mom.base.source.ddd.shared.Asset;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Scene extends Asset {
    private SceneId id;
    private DomainId domainId;
    private SceneId parentId;
    private SceneId prevId;

    private Set<SceneUnit> sceneUnits;
    private Set<Page> pages;

    protected Scene(SceneId id, String code, String name, String description, String storagePath, String version, String createdBy, String createdIP) {
        super(code, name, description, storagePath, version, createdBy, createdIP);
        this.id = id;
    }
}
