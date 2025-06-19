package com.sunsheen.mom.base.source.repository;

import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceTypeRepository extends JpaRepository<ResourceType, String> {

	ResourceType findByCode(String type);

	ResourceType findByCodeAndName(String code, String name);

	ResourceType findByCodeAndNameAndParent(String code, String name, ResourceType resourceType);

	List<ResourceType> findByCodeIn(List<String> names);

	/**
	 * @param resourceType
	 * @return
	 */
	List<ResourceType> findByParent(ResourceType resourceType);

	/**
	 * @param name
	 * @return
	 */
	List<ResourceType> findByParent_code(String name);
}
