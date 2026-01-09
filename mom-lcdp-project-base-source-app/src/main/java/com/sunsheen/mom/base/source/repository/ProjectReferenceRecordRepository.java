package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ProjectReferenceRecordRepository extends JpaRepository<ProjectReferenceRecord, String>, JpaSpecificationExecutor<ProjectReferenceRecord> {
    /**
     * 删除项目引用构件
     * @param projectName
     * @param refCode
     */
    @Modifying
    @Transactional
    @Query(value = "delete from mom_project_reference_record where project_name = :projectName and ref_code = :refCode", nativeQuery = true)
    void deleteByProjectNameAndRefCode(@Param("projectName") String projectName, @Param("refCode") String refCode);
    /**
     * 删除项目引用构件
     * @param projectName
     * @param codes
     */
    @Modifying
    @Transactional
    @Query(value = "delete from mom_project_reference_record where project_name = :projectName and ref_code in :codes", nativeQuery = true)
    void deleteByProjectNameAndRefCodes(@Param("projectName") String projectName,@Param("codes") List<String> codes);

    /**
     * 根据资源ID删除
     * @param resourceId
     */
    void deleteByResource_Id(String resourceId);

    List<ProjectReferenceRecord> findAllByResourceIn(List<Resource> resources);
}
