package com.sunsheen.mom.base.source.ddd.scene;

import java.util.List;
import java.util.Optional;

/**
 * 场景 资源库
 *
 * @author wangning 2024/05/17
 */
public interface SceneRepository {

    SceneId nextId();

    Scene save(Scene scene);

    Optional<Scene> findById(SceneId id);

    List<Scene> findAllByCode(String code);
}
