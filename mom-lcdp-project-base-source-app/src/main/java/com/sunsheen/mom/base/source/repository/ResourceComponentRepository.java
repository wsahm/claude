package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceComponentRepository extends JpaRepository<ResourceComponent, String> {
    List<ResourceComponent> findAllByNameIn(List<String> componentNames);
}
