package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Navigation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface NavigationRepository extends JpaRepository<Navigation,String>, JpaSpecificationExecutor<Navigation> {
}
