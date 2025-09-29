package com.sunsheen.mom.design.repository;

import com.sunsheen.mom.design.pojo.entity.BusinessObject;
import com.sunsheen.mom.design.pojo.entity.UmlData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UmlDataRepository extends JpaRepository<UmlData, String> {
}