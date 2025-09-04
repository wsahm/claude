package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface IndustryRepository  extends JpaRepository<Industry, String>, JpaSpecificationExecutor<Industry> {
    List<Industry> findByParent_Id(String parentId);
}
