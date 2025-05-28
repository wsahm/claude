package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;

/**
 * 视图接口
 */
public interface ViewStrategy<T extends ViewBaseDto> {
	
	public static final String CREATE_TIME = "createTime";

    T view(String rootPath, String projectName, String nodeCode);
}
