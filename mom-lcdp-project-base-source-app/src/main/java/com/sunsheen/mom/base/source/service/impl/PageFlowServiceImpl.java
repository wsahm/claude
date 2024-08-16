package com.sunsheen.mom.base.source.service.impl;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.PageFlowService;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PageFlowServiceImpl implements PageFlowService {

    private final ResourceRepository resourceRepository;

    @Override
    public Restful findAll() {
        List<Resource> resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageFlow.name());
        return Restful.builder().data(resources).build();
    }

	@Override
	public Restful<List<Resource>> findAll(BaseLimitDto limitDto) {
		Page<Resource> resources;
		if (StrUtil.isEmpty(limitDto.getName())) {
			resources = resourceRepository.findAllByResourceType_codeOrderByUpdateTimeDesc(ResourceTypeEnums.pageFlow.name(), PageRequest.of(limitDto.getPage() - 1, limitDto.getLimit()));
		} else {
			resources = resourceRepository.findAllByNameLikeAndResourceType_codeOrderByUpdateTimeDesc('%' + limitDto.getName() + '%', ResourceTypeEnums.pageFlow.name(), PageRequest.of(limitDto.getPage() - 1, limitDto.getLimit()));
		}
		return Restful.<List<Resource>>builder().count((int) resources.getTotalElements()).data(resources.getContent()).build();
	}
}
