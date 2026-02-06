package com.sunsheen.mom.base.source.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, String>, JpaSpecificationExecutor<Resource> {

	int countByResourceType_Code(String name);

	List<Resource> findAllByResourceType_codeAndCodeStartingWithAndIndustry_Id(String typeCode, String domain,
			String id);

	List<Resource> findAllByResourceType_codeAndCodeStartingWith(String typeCode, String domain);
	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.resourceType in :resourceTypes
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
	""")
	List<Resource> findAllByResourceTypeIn(@Param("resourceTypes") List<ResourceType> resourceTypes);

	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.resourceType.code = :name
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
		order by r.updateTime desc
	""")
	List<Resource> findAllByResourceType_codeOrderByUpdateTimeDesc(@Param("name") String name);

	Page<Resource> findAllByResourceType_codeOrderByUpdateTimeDesc(String name, PageRequest page);

	Page<Resource> findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc(String name, String code,
			PageRequest page);

	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.name like %:name%
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
		and r.resourceType.code = :code
		order by r.updateTime desc
	""")
	List<Resource> findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc(@Param("name") String name, @Param("code") String code);

	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.resourceType.code = :name
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
	""")
	List<Resource> findAllByResourceType_code(@Param("name") String name);

	Page<Resource> findAllByResourceType_code(String name, PageRequest page);

//	List<Resource> findByComponentParentId(String pid);

	List<Resource> findByBucket(String bucket);

	List<Resource> findByNameLike(String name);

	List<Resource> findAllByNameLikeOrderByUpdateTimeDesc(String name);

	/**
	 * @param name
	 * @return
	 */
	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.bucket = :name
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
		order by r.updateTime desc
	""")
	List<Resource> findAllByBucketOrderByUpdateTimeDesc(@Param("name") String name);

	/**
	 * @param string
	 * @param name
	 * @return
	 */
	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.name like %:name%
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
		and r.bucket = :bucket
		order by r.updateTime desc
	""")
	List<Resource> findAllByNameLikeAndBucketOrderByUpdateTimeDesc(@Param("name") String string, @Param("bucket") String name);

	/**
	 * 根据code查询
	 * @param name
	 * @return
	 */
	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.code = :name
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
	""")
	List<Resource> findAllByCode(@Param("name") String name);

	List<Resource> findAllByDomainCodeAndResourceType_Code(String domainCode, String resourceTypeCode);
	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.bucket = :bucket
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
		and r.domainCode = :domainCode
	""")
	List<Resource> findAllByDomainCodeAndBucket(@Param("domainCode") String domainCode, @Param("bucket") String bucket);
	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.resourceType.code = :resourceTypeCode
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
		and r.domainCode is null
	""")
	List<Resource> findAllByDomainCodeIsNullAndResourceType_Code(@Param("resourceTypeCode") String resourceTypeCode);

	/**
	 * 统计类型的数量
	 * @param resourceTypeCode
	 * @return
	 */
	Integer countAllByResourceType_Code(String resourceTypeCode);

	@Query("""
		select count(*)
		from Resource r
		left join Reference rf on rf.resource = r
		left join rf.parent p
		left join p.resourceType prt
		where r.resourceType.code = :resourceTypeCode
		and (p is null or prt.code = 'subDomain' or r.resourceType.code in('subDomain', 'businessComponent'))
	""")
	Integer countAllByResourceType_CodeAndBelongIsNull(@Param("resourceTypeCode") String resourceTypeCode);

    List<Resource> findByIdIn(List<String> resourceIds);

	List<Resource> findByIdIn(Collection<String> ids);
	@Query("""
		select r from Resource r 
		left join Reference rf on rf.resource.id = r.id
		where r.resourceType.code in :typeCodes
		and (rf.parent is null or r.resourceType.code in('subDomain', 'businessComponent'))
	""")
	List<Resource> findAllByResourceType_codeIn(@Param("typeCodes") List<String> typeCodes);
}
