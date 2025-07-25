package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Reference;

import java.util.List;
import java.util.Map;

public interface ReferenceService {

	List<Reference> findByTypeCode(String typeCode);

	List<Reference> save(List<Reference> references);

	Map<String, Reference> findAllToMap();

	/**
	 * 根据资源id删除关联
	 * @param deleteRefIds
	 */
	void deleteByResourceIds(List<String> deleteRefIds);
}
