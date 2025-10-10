package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project,String>, JpaSpecificationExecutor<Project> {
    Project getByMomrcProjectId(String momrcProjectId);

    Project findByMomrcProjectId(String momrcProjectId);

    String id(Integer id);
}
