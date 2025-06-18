package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.ComponentGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComponentGroupRepository extends JpaRepository<ComponentGroup, String>, JpaSpecificationExecutor<ComponentGroup> {

	List<ComponentGroup> findByPidAndType(String pid, String type);

	List<ComponentGroup> findByType(String type);
}
