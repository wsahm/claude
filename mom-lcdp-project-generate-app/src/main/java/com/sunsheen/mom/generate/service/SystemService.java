package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface SystemService {

    Restful getDefaultInfo();

	/**
	 * @param string
	 * @return
	 */
	Restful<?> navigation(String string);
}
