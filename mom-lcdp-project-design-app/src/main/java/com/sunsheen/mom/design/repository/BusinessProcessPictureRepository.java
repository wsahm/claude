package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessProcessPicture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessProcessPictureRepository extends JpaRepository<BusinessProcessPicture,String>, JpaSpecificationExecutor<BusinessProcessPicture> {



}
