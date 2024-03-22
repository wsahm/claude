package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.RelEntity;

import java.util.List;

import org.apache.ibatis.annotations.Param;

public interface RelMapper {

    int addPageAndCompRels(@Param("rels") List<RelEntity> rels);

    int addFlowAndCompRels(@Param("rels") List<RelEntity> rels);

    int addCompPageAndFlowRels(@Param("rels") List<RelEntity> rels);

    int addCompInnerRels(@Param("rels") List<RelEntity> rels);

    int addServAndCompRels(@Param("rels") List<RelEntity> rels);

    int addUnitAndLibRels(@Param("rels") List<RelEntity> rels);
}
