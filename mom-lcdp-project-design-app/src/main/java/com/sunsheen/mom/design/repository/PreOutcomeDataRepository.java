package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.PreOutcomeData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreOutcomeDataRepository extends JpaRepository<PreOutcomeData,String>, JpaSpecificationExecutor<PreOutcomeData> {

    PreOutcomeData findByTaskIdAndProjectId(String taskId, String projectId);
}
