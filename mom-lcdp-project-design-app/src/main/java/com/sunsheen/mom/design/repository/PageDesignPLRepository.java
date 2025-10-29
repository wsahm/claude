package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.PageDesignPL;
import com.sunsheen.mom.design.pojo.entity.PageDesignSA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PageDesignPLRepository extends JpaRepository<PageDesignPL,String>, JpaSpecificationExecutor<PageDesignPL> {
    PageDesignPL findByItemId(String itemId);

    List<PageDesignPL> findByUseCaseDiagramId(String useCaseDiagramId);

    String id(String id);
}
