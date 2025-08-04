package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.FieldAndModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FieldAndModelRepository extends JpaRepository<FieldAndModel, String>, JpaSpecificationExecutor<FieldAndModel> {

	List<FieldAndModel> findAllFieldAndModelByDataId(String id);
}
