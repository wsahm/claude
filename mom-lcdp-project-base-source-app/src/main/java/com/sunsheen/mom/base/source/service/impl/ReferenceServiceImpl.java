package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.service.ReferenceService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReferenceServiceImpl implements ReferenceService {

	private final ReferenceRepository referenceRepository;

	public List<Reference> findByTypeCode(String typeCode) {
		Specification<Reference> specification = (root, criteriaQuery, criteriaBuilder) -> {
			Join<Reference, Resource> join = root.join("resource", JoinType.LEFT);
			Join<Resource, ResourceType> join1 = join.join("resourceType", JoinType.LEFT);
			// 查询条件的集合
			List<Predicate> list = new ArrayList<>();
			list.add(criteriaBuilder.equal(join1.get("code"), ResourceTypeEnums.domain.name()));
			list.add(criteriaBuilder.isNull(root.get("parent")));
			// 转数组
			return criteriaBuilder.and(list.toArray(new Predicate[list.size()]));
		};
		return referenceRepository.findAll(specification);
	}

	@Override
	public List<Reference> save(List<Reference> references) {
		if (CollUtil.isEmpty(references)) {
			return Collections.emptyList();
		}

		// 1. 先对传入的列表去重（处理同一批次中的重复）
		Map<String, Reference> uniqueReferences = new LinkedHashMap<>();
		for (Reference ref : references) {
			String key = generateKey(ref);
			uniqueReferences.putIfAbsent(key, ref);  // 只保留第一个
		}

		// 2. 查询数据库中已存在的记录
		Set<Resource> resourceSet = uniqueReferences.values().stream()
				.map(Reference::getResource)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

		List<Reference> existingReferences = CollUtil.isEmpty(resourceSet)
				? Collections.emptyList()
				: referenceRepository.findByResourceIn(resourceSet);

		// 3. 构建已存在的组合键集合
		Set<String> existingReferenceKeys = existingReferences.stream()
				.map(this::generateKey)
				.collect(Collectors.toSet());

		// 4. 过滤掉已经存在的组合
		List<Reference> saveRef = uniqueReferences.values().stream()
				.filter(ref -> !existingReferenceKeys.contains(generateKey(ref)))
				.collect(Collectors.toList());

		// 5. 为新对象设置ID
		saveRef.forEach(ref -> {
			if (StrUtil.isEmpty(ref.getId())) {
				ref.setId(StrUtil.getPrimaryKey());
			}
		});

		return referenceRepository.saveAll(saveRef);
	}

	/**
	 * 生成唯一键，用于去重判断
	 */
	private String generateKey(Reference ref) {
		String resourceId = (ref.getResource() != null) ? ref.getResource().getId() : "NULL";
		String parentId = (ref.getParent() != null) ? ref.getParent().getId() : "NULL";
		return resourceId + "|" + parentId;
	}

	@Override
	public Map<String, Reference> findAllToMap() {
		List<Reference> references = referenceRepository.findAll();
		Map<String, Reference> referenceMap = new HashMap<>();
		for (Reference reference : references) {
			String id = reference.getResource().getId();
			referenceMap.put(id, reference);
		}
		return referenceMap;
	}

	@Override
	public void deleteByResourceIds(List<String> deleteRefIds) {
		referenceRepository.deleteAllByResourceIdIn(deleteRefIds);
	}
}
