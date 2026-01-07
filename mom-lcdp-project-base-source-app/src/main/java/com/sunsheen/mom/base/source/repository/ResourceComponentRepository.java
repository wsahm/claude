package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
@Repository
public interface ResourceComponentRepository extends JpaRepository<ResourceComponent, String> {
}
