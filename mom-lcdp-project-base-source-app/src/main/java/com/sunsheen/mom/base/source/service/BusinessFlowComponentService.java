package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.PageFlowComponent;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.PageFlowComponentVo;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;

public interface BusinessFlowComponentService {

	Restful<List<PageFlowComponentVo>> findAll(ComponentLimitDto limitDto);

	Restful<ComponentTreeVo> tree();

	Restful<?> edit(String id, String name, String description);

	Restful<PageFlowComponentVo> findDetails(String id);

	Restful<List<Resource>> findAll();

	Restful<?> delete(String id);
}
