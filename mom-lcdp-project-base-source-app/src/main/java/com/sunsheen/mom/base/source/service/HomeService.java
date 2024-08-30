package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.HotCount;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;

import java.util.List;

public interface HomeService {

    Restful count();

    Restful hotResourceCount(int top);

	/**
	 * 获取物质编码含义
	 */
	Restful<String> getCodeDetail(String code);

	Restful<List<HotCount>> hotCount(BaseLimitDto limitDto);
}
