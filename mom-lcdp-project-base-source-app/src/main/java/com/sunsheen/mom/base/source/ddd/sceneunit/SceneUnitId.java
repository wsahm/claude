package com.sunsheen.mom.base.source.ddd.sceneunit;

/**
 * 场景单元 Id
 *
 * @author wangning 2024/05/17
 */
public record SceneUnitId(String id) {
    public SceneUnitId(Long id) {
        this(String.valueOf(id));
    }
}
