package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, String>, JpaSpecificationExecutor<Resource> {

    int countByResourceType_Code(String name);

    List<Resource> findAllByResourceType_codeAndCodeStartingWith(String typeCode, String domain);

    List<Resource> findAllByResourceType_codeAndCodeStartingWithAndNameLike(String typeCode, String domain, String condition);

    List<Resource> findAllByResourceTypeIn(List<ResourceType> resourceTypes);

    List<Resource> findAllByResourceType_codeOrderByUpdateTimeDesc(String name);

    List<Resource> findAllByResourceType_code(String name);
}
