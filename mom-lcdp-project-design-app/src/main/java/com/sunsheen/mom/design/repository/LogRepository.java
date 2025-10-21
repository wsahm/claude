package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, String>, JpaSpecificationExecutor<Log> {
    List<Log> findByUnionId(String unionId);

    List<Log> findByUnionIdOrderByOperTimeDesc(String unionId);
}
