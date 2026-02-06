package com.sunsheen.mom.base.source.service;

import java.util.List;

import com.sunsheen.mom.base.source.pojo.dto.ComponentLimitDto;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.pojo.vo.RecommendVo;
import com.sunsheen.mom.base.source.pojo.vo.ResourceVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.base.source.pojo.entity.Resource;

public interface ResourceService {

	Restful find(String id);

	Restful findChildren(String id, List<String> skip);

	Restful<DownloadVo> zipHpk(String id);

	Restful delete(String id);

	Restful<?> enable(String id, String enable);

	/**
	 * @param limitDto
	 * @return
	 */
	Restful<?> find(ComponentLimitDto limitDto);

	/**
	 * 获取所有子资源类型id
	 * @param id
	 * @return
	 */
	Restful<List<String>> getAllChildResourceTypeIds(String id, List<ResourceTypeEnums> needTypes);

	/**
	 * 更新
	 * @param vo
	 */
	Restful update(ResourceVo vo);

	/**
	 * 查询某个资源的版本
	 * @param id
	 * @return
	 */
	Restful<?> findVersion(String id);

	/**
	 * 根据物质编码查询最新的资源
	 * @param code
	 * @return
	 */
    Restful<Resource> findLatestByCode(String code);

    /**
     * 查询资源的概要信息
     * @param id
     * @return
     */
    Restful<Resource> findById(String id);

    /**
     * 根据资源名称匹配相似的资源
     * @param name
     * @param typeCode
     * @return
     */
    Restful<List<RecommendVo>> findLike(String name, String typeCode);

    /**
     * 获取资源元数据
     * @param id
     * @return
     */
    Restful<?> getMeta(String id);

	Restful<DownloadVo> zipHpkByType(String type);
}
