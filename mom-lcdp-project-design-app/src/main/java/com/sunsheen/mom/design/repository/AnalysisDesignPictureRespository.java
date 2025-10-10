package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.AnalysisDesignPicture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalysisDesignPictureRespository extends JpaRepository<AnalysisDesignPicture,String>, JpaSpecificationExecutor<AnalysisDesignPicture> {
    AnalysisDesignPicture getAnalysisDesignPictureByTypeAndItermId(String type, String itermId);
}
