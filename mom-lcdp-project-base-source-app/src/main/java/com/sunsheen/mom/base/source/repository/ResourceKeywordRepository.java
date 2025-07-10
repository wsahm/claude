package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.ResourceKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceKeywordRepository extends JpaRepository<ResourceKeyword, String>, JpaSpecificationExecutor<ResourceKeyword> {

}
