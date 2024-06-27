package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.ResourceReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceReviewRepository extends JpaRepository<ResourceReview, String>, JpaSpecificationExecutor<ResourceReview> {

    boolean existsByFileNameAndCreator(String fileName, String userId);

    ResourceReview findByFileNameAndType_code(String fileName, String name);
}
