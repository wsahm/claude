package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.query.QueryReferenceDto;
import com.sunsheen.mom.base.source.pojo.query.ReferenceIdProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface ReferenceRepository extends JpaRepository<Reference, String>, JpaSpecificationExecutor<Reference> {
	List<Reference> findByResourceIn(Set<Resource> resources);

    List<Reference> findByResource_idIn(Collection<String> resourceIds);

	List<Reference> findByParent(Resource parent);
	List<Reference> findByParent_id(String id);

	List<Reference> findAllByParentAndResource_ResourceType_CodeIn(Resource parent, List<String> types);

	Page<Reference> findByParent(Resource parent, PageRequest pageRequest);

	/**
	 * 找到资源类型为typeCodes的引用
	 * @param typeCodes
	 * @return
	 */
	List<Reference> findByResourceResourceTypeCodeIn(List<String> typeCodes);

	List<Reference> findByResource_resourceType_codeInAndParent(List<String> objectType, Resource resource);

	List<Reference> findByResource(Resource scene);

	List<Reference> findByParentIn(List<Resource> resources);
	@Query("""
		select rf from Reference rf
		where (rf.resource.resourceType.code = :typeCode or rf.resource.resourceType.code = 'subDomain' 
			or rf.resource.resourceType.code = 'domain')
		and rf.parent IN :resources
	""")
	List<Reference> findByResource_resourceType_codeAndParentIn(@Param("typeCode") String typeCode, @Param("resources") List<Resource> resources);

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
            left join mom_resource rs on r.resouce = rs.id
            left join mom_resource_type rt on rs.resource_type = rt.id
            where rt.code = :typeCode
            limit 1 offset 5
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

	@Transactional
	@Modifying
	@Query("DELETE FROM Reference r WHERE r.resource.id IN :deleteRefIds")
	void deleteAllByResourceIdIn(@Param("deleteRefIds") List<String> deleteRefIds);

	/**
	 * 找到父级为空的并且资源类型为typeCode的引用
	 * @param typeCode
	 * @return
	 */
	@Query("""
		SELECT rf FROM Reference rf
		left join Resource r on r.id = rf.resource.id
		left join ResourceType rt on r.resourceType.id = rt.id
		WHERE rf.parent.id is null and rt.code = :typeCode
		""")
	List<Reference> findByParentIdIsNullAndResourceTypeCode(@Param("typeCode") String typeCode);

    /**
     * 获取重构候选模板下的外部服务构件
     * @param id
     * @return
     */
    @Query("""
        SELECT rf FROM Reference rf WHERE rf.parent.id = :id and rf.resource.resourceType.code = :typeCode
        """)
    List<Reference> findByParentIdAndTypeCode(@Param("id")String id, @Param("typeCode")String typeCode);

    /**
     * 找到资源类型为typeCode的引用
     * @param typeCode
     * @return
     */
    @Query("""
		SELECT NEW com.sunsheen.mom.base.source.pojo.query.QueryReferenceDto(
				rf.id,
				NEW com.sunsheen.mom.base.source.pojo.query.ResourceDto(r.id, r.code, r.name, r.bucket, rt, r.version, r.enabled),
				NEW com.sunsheen.mom.base.source.pojo.query.ResourceDto(p.id, p.code, p.name, p.bucket, pt, p.version, p.enabled)
		)  FROM Reference rf
		left join Resource p on p.id = rf.parent.id
		left join Resource r on r.id = rf.resource.id
		left join ResourceType pt on pt.id = p.resourceType.id
		left join ResourceType rt on r.resourceType.id = rt.id
		WHERE rt.code = :typeCode
		""")
    List<QueryReferenceDto> findParentByResourceTypeCode(@Param("typeCode") String typeCode);

    /**
     * 找到资源id为ids的引用
     * @param ids
     * @return
     */
    @Query("""
		SELECT NEW com.sunsheen.mom.base.source.pojo.query.QueryReferenceDto(
				rf.id,
				NEW com.sunsheen.mom.base.source.pojo.query.ResourceDto(r.id, r.code, r.name, r.bucket, rt, r.version, r.enabled),
				NEW com.sunsheen.mom.base.source.pojo.query.ResourceDto(p.id, p.code, p.name, p.bucket, pt, p.version, p.enabled)
		)  FROM Reference rf
		left join Resource p on p.id = rf.parent.id
		left join Resource r on r.id = rf.resource.id
		left join ResourceType pt on pt.id = p.resourceType.id
		left join ResourceType rt on r.resourceType.id = rt.id
		WHERE r.id in (:ids)
		""")
    List<QueryReferenceDto> findParentByResourceIdIn(@Param("ids") Set<String> ids);

    List<Reference> findAllByParentIn(List<Resource> resources);

	Reference findByResourceAndParent(Resource resource, Resource parent);

	int countByResourceAndParent(Resource resource, Resource parent);
}
