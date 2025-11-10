package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.ERDiagramEnterprise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ERDiagramEnterpriseRespository extends JpaRepository<ERDiagramEnterprise, Long> {
    Optional<ERDiagramEnterprise> findByAreaSceneId(String areaSceneId);
}
