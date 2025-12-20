package com.sunsheen.mom.generate.repository;

import com.sunsheen.mom.generate.pojo.entity.DeployPrecessEntity;
import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeployPrecessRepository extends JpaRepository<DeployPrecessEntity, String>,
        JpaSpecificationExecutor<DeployPrecessEntity>  {
    DeployPrecessEntity findByDeployRecordIdAndStage(String deployPackageId, Integer stage);

    List<DeployPrecessEntity> findAllByDeployRecordIdOrderByStageAsc(String deployRecordId);
}
