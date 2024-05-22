package com.sunsheen.mom.base.source.ddd.scene;

/**
 * 场景Id
 *
 * @author wangning 2024/05/22
 */
public record SceneId(String id) {
    public SceneId(Long id) {
        this(String.valueOf(id));
    }
}
