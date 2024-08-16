package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ReferenceRepository extends JpaRepository<Reference, String>, JpaSpecificationExecutor<Reference> {
    List<Reference> findByResourceIn(Set<Resource> resources);

    List<Reference> findByParent(Resource parent);

    Page<Reference> findByParent(Resource parent, PageRequest pageRequest);

    List<Reference> findByResource_resourceType_codeInAndParent(List<String> objectType, Resource resource);

    List<Reference> findByResource(Resource scene);

    List<Reference> findByParentIn(List<Resource> resources);

    boolean existsByResource(Resource res);
}
