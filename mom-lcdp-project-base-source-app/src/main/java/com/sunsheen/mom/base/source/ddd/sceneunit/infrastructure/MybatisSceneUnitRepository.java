package com.sunsheen.mom.base.source.ddd.sceneunit.infrastructure;

import cn.hutool.core.lang.Snowflake;
import com.sunsheen.mom.base.source.dao.v1.SceneUnitAggregateMapper;
import com.sunsheen.mom.base.source.ddd.sceneunit.SceneUnit;
import com.sunsheen.mom.base.source.ddd.sceneunit.SceneUnitId;
import com.sunsheen.mom.base.source.ddd.sceneunit.SceneUnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@RequiredArgsConstructor
@Component
public class MybatisSceneUnitRepository implements SceneUnitRepository {
    private final SceneUnitAggregateMapper mapper;
    private final Snowflake snowflake = new Snowflake();

    @Override
    public SceneUnitId nextId() {
        return new SceneUnitId(snowflake.nextId());
    }

    @Override
    public SceneUnit save(SceneUnit unit) {
        mapper.save(unit);
        return unit;
    }

    @Override
    public Optional<SceneUnit> findById(SceneUnitId id) {
        return mapper.findById(id);
    }

}
