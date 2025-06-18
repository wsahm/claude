package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryProcessDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryViewDto;
import com.sunsheen.mom.generate.pojo.vo.FactoryViewVo;

/**
 * 工厂视图
 * @author ws
 */
public interface FactoryViewService {

	Restful<FactoryViewVo> get(String projectName, String code);

	Restful create(AddDto addDto);

	Restful save(FactoryViewDto saveDto);

	Restful delete(String projectName, String code);

	Restful rename(String projectName, String code, String name);
}
