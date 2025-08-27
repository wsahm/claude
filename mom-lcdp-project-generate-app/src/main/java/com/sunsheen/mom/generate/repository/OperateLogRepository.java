package com.sunsheen.mom.generate.repository;

import com.sunsheen.mom.generate.pojo.entity.LogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface OperateLogRepository extends JpaRepository<LogEntity, String>, JpaSpecificationExecutor<LogEntity>  {
}
