package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.generate.pojo.dto.PageConditionDto;
import com.sunsheen.mom.generate.pojo.dto.PageObjectLibDto;

public interface BaseSourceService {

    Restful treeFromDomain(String condition, String fromScene, String domainType);

    Restful component();

    Restful objectLib(PageObjectLibDto pageObjectLibDto);

    Restful docu(String id);

    Restful service(PageConditionDto pageConditionDto);

    Restful maven(MavenDto mavenDto);

    Restful getMaven();

	/**
	 * @param condition
	 * @param typeCode
	 * @param isAll
	 * @return
	 */
	Restful treeFromScene(String condition, String typeCode, boolean isAll);
}
