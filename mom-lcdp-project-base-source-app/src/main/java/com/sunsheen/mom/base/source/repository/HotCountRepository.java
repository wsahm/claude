package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.HotCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface HotCountRepository extends JpaRepository<HotCount, String>, JpaSpecificationExecutor<HotCount> {

	HotCount findByName(String name);


}
