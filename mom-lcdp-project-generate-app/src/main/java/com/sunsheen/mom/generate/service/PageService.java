package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageDto;

public interface PageService {

    Restful get(String projectName, String code);

    Restful getSystem(String projectName, String code);

    Restful saveSystem(PageDto pageDto);

    Restful create(AddDto addDto);

    Restful save(PageDto pageDto);

    Restful copy(PageDto pageDto);

    Restful delete(String projectName, String code);

    Restful rename(String projectName, String code, String name);

	/**
	 * @param projectName
	 * @param code
	 * @param type
	 * @return
	 */
	Restful find(String projectName, String code, String type);

    /**
     * 获取页面列表
     * @param projectName 项目名
     * @return
     */
    Restful list(String projectName);
}
