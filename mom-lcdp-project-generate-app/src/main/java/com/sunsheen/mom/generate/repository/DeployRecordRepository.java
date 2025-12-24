package com.sunsheen.mom.generate.repository;

import com.sunsheen.mom.generate.pojo.entity.DeployRecordEntity;
import com.sunsheen.mom.generate.pojo.entity.LogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeployRecordRepository extends JpaRepository<DeployRecordEntity, String>,
        JpaSpecificationExecutor<DeployRecordEntity>  {
    List<DeployRecordEntity> queryByDeployPackageIdOrderByCreateTimeDesc(String deployPackageId);
}
