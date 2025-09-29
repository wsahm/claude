package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.PageDesignView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PageDesignViewRepository extends JpaRepository<PageDesignView,String>, JpaSpecificationExecutor<PageDesignView> {
    PageDesignView findByUseCaseDiagramId(String useCaseDiagramId);
}
