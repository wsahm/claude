package com.sunsheen.mom.base.source.ddd.scene.infrastructure;

import cn.hutool.core.lang.Snowflake;
import com.sunsheen.mom.base.source.dao.v1.SceneAggregateMapper;
import com.sunsheen.mom.base.source.ddd.scene.Scene;
import com.sunsheen.mom.base.source.ddd.scene.SceneId;
import com.sunsheen.mom.base.source.ddd.scene.SceneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 场景资源库，Mybatis实现
 */
@Component
@RequiredArgsConstructor
public class MybatisSceneRepository implements SceneRepository {
    private final SceneAggregateMapper mapper;
    private final Snowflake snowflake = new Snowflake();

    @Override
    public SceneId nextId() {
        return new SceneId(snowflake.nextId());
    }

    @Override
    public Scene save(Scene scene) {
        mapper.save(scene);
        return scene;
    }

    @Override
    public Optional<Scene> findById(SceneId id) {
        return mapper.findById(id);
    }

    @Override
    public List<Scene> findAllByCode(String code) {
        return mapper.findAllByCode(code);
    }
}
