package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.BusinessComponentDto;
import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.common.pojo.Restful;

import java.io.File;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
public interface ServiceComponentService {


	Restful<ComponentTreeVo> tree();

	Restful<?> findAll(ComponentLimitDto limitDto);

	Restful<?> find(String id);

	Restful<?> update(ResourceVo resourceVo);
}
