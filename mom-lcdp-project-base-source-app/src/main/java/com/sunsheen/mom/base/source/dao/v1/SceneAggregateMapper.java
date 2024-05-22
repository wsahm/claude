package com.sunsheen.mom.base.source.dao.v1;

import com.sunsheen.mom.base.source.ddd.scene.Scene;
import com.sunsheen.mom.base.source.ddd.scene.SceneId;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface SceneAggregateMapper {

    void save(@Param("item") Scene scene);

    Optional<Scene> findById(@Param("id") SceneId id);

    List<Scene> findAllByCode(@Param("code") String code);
}
