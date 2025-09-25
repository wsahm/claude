package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Major;
import com.sunsheen.mom.design.pojo.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MajorRepository extends JpaRepository<Major, String>, JpaSpecificationExecutor<Major> {
    Major findByNameAndProjectName(String name, String projectName);
}