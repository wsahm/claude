package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface HomeService {

    Restful count();

    Restful hotResourceCount(int top);

	/**
	 * 获取物质编码含义
	 */
	Restful<String> getCodeDetail(String code);
}
