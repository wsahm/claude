package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Maven;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MavenRepository extends JpaRepository<Maven, String> {
}
