package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.BusinessComponent;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.List;

/**
 * @author wanfulin
 * @date 2024.10.30
 */
public interface BusinessComponentService {


	Restful<ComponentTreeVo> tree();

	Restful<List<BusinessComponent>> findAll(ComponentLimitDto limitDto);

	Restful<DownloadVo> zipHpk(String id);

	Restful<?> delete(String id);

	Restful<?> update(BusinessComponent businessComponent);

	Restful<BusinessComponent> find(String id);
}
