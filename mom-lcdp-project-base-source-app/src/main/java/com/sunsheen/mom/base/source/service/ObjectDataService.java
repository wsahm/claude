package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.vo.ObjectDataVo;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.Restful;

import java.util.Map;

public interface ObjectDataService {

	Restful find(ResourceLimitDto resourceLimitDto);

	Restful<ObjectDataVo> findObjectById(String id);

	Restful<?> editObject(String id, String name, String description);

	Restful<ObjectDataVo> findServiceById(String id);

	Restful<?> editService(String id, String name, String description);

	Restful<Map<String, Integer>> findTree();

	Restful<?> findService(ResourceLimitDto resourceLimitDto);

	/**
	 * 获取全部数据对象
	 * @return
	 */
	Restful<?> findAllData();

    /**
     * 获取全部角色
     * @return
     */
    Restful<?> findAllRole();
}
