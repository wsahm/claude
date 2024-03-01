package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.RelEntity;

import java.util.List;

public interface RelMapper {

    int addPageAndCompRels(List<RelEntity> rels);

    int addFlowAndCompRels(List<RelEntity> rels);

    int addCompPageAndFlowRels(List<RelEntity> rels);

    int addCompInnerRels(List<RelEntity> rels);

    int addServAndCompRels(List<RelEntity> rels);

    int addUnitAndLibRels(List<RelEntity> rels);
}
