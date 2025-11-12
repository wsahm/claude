package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessProcessPicture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessProcessPictureRepository extends JpaRepository<BusinessProcessPicture,String>, JpaSpecificationExecutor<BusinessProcessPicture> {


    List<BusinessProcessPicture> findByProjectId(String projectId);

    BusinessProcessPicture findByBusinessProcessDiagramId(String businessProcessDiagramId);
}
