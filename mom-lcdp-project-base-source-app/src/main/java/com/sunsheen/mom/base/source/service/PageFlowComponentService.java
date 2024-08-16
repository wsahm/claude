package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;
import java.util.Map;

/**
 * @author wanfulin
 * @date 2024.8.15
 */
public interface PageFlowComponentService {
	Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto);

	Restful<Map<String, Integer>> tree();

	Restful<?> edit(String id, String name, String description);

	Restful<PageFlowComponentVo> findDetails(String id);
}
