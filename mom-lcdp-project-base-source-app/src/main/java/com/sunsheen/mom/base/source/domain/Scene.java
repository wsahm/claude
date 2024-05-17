package com.sunsheen.mom.base.source.domain;

import com.sunsheen.mom.base.source.domain.id.DomainId;
import com.sunsheen.mom.base.source.domain.id.SceneId;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
public class Scene extends Asset {
    private SceneId id;
    private DomainId domainId;
    private SceneId parentId;
    private SceneId prevId;

    private Set<SceneUnit> sceneUnits;
    private Set<Page> pages;

    public Scene(SceneMetadata sceneMetadata) {
        setCode(sceneMetadata.getMeta().getCode());
    }
}
