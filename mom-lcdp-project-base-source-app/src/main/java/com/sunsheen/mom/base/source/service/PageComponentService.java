package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;

import java.util.List;
import java.util.Map;

public interface PageComponentService {
	Restful findAll();

	Restful<List<PageComponentVo>> findAll(ComponentLimitDto limitDto);

	Restful<?> findDetails(String id);

	Restful<ComponentTreeVo> tree();

	Restful<?> edit(String id, String name, String description);

	/**
	 * 获取该组合组件下的页面逻辑流
	 * @param pageId
	 * @return
	 */
	Restful<?> findPageFlow(String pageId);
}
