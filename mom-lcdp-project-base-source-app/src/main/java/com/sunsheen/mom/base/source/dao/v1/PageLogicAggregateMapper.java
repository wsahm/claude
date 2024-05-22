package com.sunsheen.mom.base.source.dao.v1;

import com.sunsheen.mom.base.source.ddd.pagelogic.PageLogic;
import com.sunsheen.mom.base.source.ddd.pagelogic.PageLogicId;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PageLogicAggregateMapper {
    void save(@Param("logic") PageLogic pageLogic);

    Optional<PageLogic> findById(@Param("id") PageLogicId id);

    List<PageLogic> findAllByCode(@Param("code") String code);
}
