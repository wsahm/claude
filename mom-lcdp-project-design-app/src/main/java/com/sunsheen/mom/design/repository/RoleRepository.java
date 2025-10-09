package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    List<Role> findByType(int type);
    Optional<Role> findByCode(String code);

    Role findByNameAndProjectId(String name, String projectId);

    List<Role> findByProjectId(String projectId);
}