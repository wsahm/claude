package com.sunsheen.mom.base.source.ddd.sceneunit;

import java.util.Optional;

/**
 * 场景单元
 *
 * @author wangning 2024/05/17
 */
public interface SceneUnitRepository {
    SceneUnitId nextId();

    SceneUnit save(SceneUnit unit);

    Optional<SceneUnit> findById(SceneUnitId unitId);
}
