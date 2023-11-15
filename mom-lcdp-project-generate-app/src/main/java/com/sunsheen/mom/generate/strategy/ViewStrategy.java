package com.sunsheen.mom.generate.strategy;

import com.sunsheen.mom.generate.pojo.dto.view.ViewBaseDto;

/**
 * 视图接口
 */
public interface ViewStrategy<T extends ViewBaseDto> {

    T view(String projectName, String nodeCode, String nodeType);
}
