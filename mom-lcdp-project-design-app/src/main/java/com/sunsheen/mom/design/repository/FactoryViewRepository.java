package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.AnalysisDesignPicture;
import com.sunsheen.mom.design.pojo.entity.FactoryView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactoryViewRepository extends JpaRepository<FactoryView,String>, JpaSpecificationExecutor<FactoryView> {
    FactoryView findByFactoryId(String factoryId);
}
