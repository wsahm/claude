package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.PageDesignSA;
import com.sunsheen.mom.design.pojo.entity.UseCaseDiagram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PageDesignSARepository extends JpaRepository<PageDesignSA,String>, JpaSpecificationExecutor<PageDesignSA> {
    PageDesignSA findByItemId(String itemId);

    List<PageDesignSA> findByUseCaseDiagramId(String useCaseDiagramId);
}
