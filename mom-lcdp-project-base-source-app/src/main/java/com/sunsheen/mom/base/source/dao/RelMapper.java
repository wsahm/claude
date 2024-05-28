package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RelMapper {

    int addPageAndCompRels(@Param("rels") List<RelEntity> rels);

    int addFlowAndCompRels(@Param("rels") List<RelEntity> rels);

    int addCompPageAndFlowRels(@Param("rels") List<RelEntity> rels);

    int addCompInnerRels(@Param("rels") List<RelEntity> rels);

    int addServAndCompRels(@Param("rels") List<RelEntity> rels);

    int addUnitAndLibRels(@Param("rels") List<RelEntity> rels);

    List<RelEntity> findUnitAndLibRelByUnitId(@Param("unitId") String unitId);

    int saveAllUnitAndLibRel(@Param("entities") List<RelEntity> relEntities);
}
