package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.query.ReferenceIdProjection;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.zip.ZipFile;

@Repository
public interface ReferenceRepository extends JpaRepository<Reference, String>, JpaSpecificationExecutor<Reference> {
	List<Reference> findByResourceIn(Set<Resource> resources);

	List<Reference> findByParent(Resource parent);

	Page<Reference> findByParent(Resource parent, PageRequest pageRequest);

	List<Reference> findByResource_resourceType_codeInAndParent(List<String> objectType, Resource resource);

	List<Reference> findByResource(Resource scene);

	List<Reference> findByParentIn(List<Resource> resources);

	boolean existsByResource(Resource res);

	@Query(value = """
        WITH RECURSIVE reference_tree AS (
            SELECT id, resource, parent
            FROM mom_reference
            WHERE parent = :parentId
            
            UNION ALL
            
            SELECT r.id, r.resource, r.parent
            FROM mom_reference r
            INNER JOIN reference_tree rt ON r.parent = rt.resource
        )
        SELECT * FROM reference_tree
        """, nativeQuery = true)
	List<Reference> findNestedChildren(@Param("parentId") String parentId);

	@Query("""
		SELECT NEW com.sunsheen.mom.base.source.pojo.query.ReferenceIdProjection(
			rf.id,
			rf.resource.id,
			rf.parent.id)
			FROM Reference rf left join Resource rs on rs.id = rf.resource.id
			left join ResourceType rt on rs.resourceType.id = rt.id
			WHERE rt.code in (:resources)
		""")
	List<ReferenceIdProjection> findProjectionsByResourceTypeCode(@Param("resources")List<String> resources);
}
