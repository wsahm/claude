package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * @author wanfulin
 * @date 2024.8.15
 */
public interface PageFlowComponentService {
	Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto);

	Restful<ComponentTreeVo> tree();

	Restful<?> edit(String id, String name, String description);

	Restful<?> findDetails(String id);

	Restful<?> findAll();

	ResponseEntity<?> findBaseJs();

	/**
	 * 按照域分类查询页面逻辑流树
	 * @param queryParams
	 * @return
	 */
    Restful<ComponentTreeVo> treeByDomain();
}
