package com.sunsheen.mom.base.source.dao.v1;

import com.sunsheen.mom.base.source.ddd.sceneunit.SceneUnit;
import com.sunsheen.mom.base.source.ddd.sceneunit.SceneUnitId;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface SceneUnitAggregateMapper {
    void save(@Param("item") SceneUnit unit);

    Optional<SceneUnit> findById(@Param("id") SceneUnitId id);

    List<SceneUnit> findAllByCode(@Param("code") String code);
}
