package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceComponentRepository extends JpaRepository<ResourceComponent, String>, JpaSpecificationExecutor<ResourceComponent> {
    List<ResourceComponent> findAllByNameIn(List<String> componentNames);

    List<ResourceComponent> findAllByType(String type);

    List<ResourceComponent> findAllByTypeAndResourceIdIn(String componentType, List<String> resourceIds);

    ResourceComponent findByTypeAndResourceId(String componentType, String resourceId);


    int countByType(String type);

    void deleteAllByResourceId(String resourceId);
}
