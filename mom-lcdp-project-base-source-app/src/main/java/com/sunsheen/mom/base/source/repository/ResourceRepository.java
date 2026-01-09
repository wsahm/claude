package com.sunsheen.mom.base.source.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, String>, JpaSpecificationExecutor<Resource> {

	int countByResourceType_Code(String name);

	List<Resource> findAllByResourceType_codeAndCodeStartingWithAndIndustry_Id(String typeCode, String domain,
			String id);

	List<Resource> findAllByResourceType_codeAndCodeStartingWith(String typeCode, String domain);

	List<Resource> findAllByResourceTypeIn(List<ResourceType> resourceTypes);

	List<Resource> findAllByResourceType_codeOrderByUpdateTimeDesc(String name);

	Page<Resource> findAllByResourceType_codeOrderByUpdateTimeDesc(String name, PageRequest page);

	Page<Resource> findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc(String name, String code,
			PageRequest page);

	List<Resource> findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc(String name, String code);

	List<Resource> findAllByResourceType_code(String name);

	Page<Resource> findAllByResourceType_code(String name, PageRequest page);

//	List<Resource> findByComponentParentId(String pid);

	List<Resource> findByBucket(String bucket);

	List<Resource> findByNameLike(String name);

	List<Resource> findAllByNameLikeOrderByUpdateTimeDesc(String name);

	/**
	 * @param name
	 * @return
	 */
	List<Resource> findAllByBucketOrderByUpdateTimeDesc(String name);

	/**
	 * @param string
	 * @param name
	 * @return
	 */
	List<Resource> findAllByNameLikeAndBucketOrderByUpdateTimeDesc(String string, String name);

	/**
	 * 根据code查询
	 * @param name
	 * @return
	 */
	List<Resource> findAllByCode(String name);

	List<Resource> findAllByDomainCodeAndResourceType_Code(String domainCode, String resourceTypeCode);
	List<Resource> findAllByDomainCodeAndBucket(String domainCode, String bucket);

	List<Resource> findAllByDomainCodeIsNullAndResourceType_Code(String resourceTypeCode);

	/**
	 * 统计类型的数量
	 * @param resourceTypeCode
	 * @return
	 */
	Integer countAllByResourceType_Code(String resourceTypeCode);

    List<Resource> findByIdIn(List<String> resourceIds);

	List<Resource> findByIdIn(Collection<String> ids);
}
