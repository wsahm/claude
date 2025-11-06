package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.query.TreeQueryParams;
import com.sunsheen.mom.base.source.pojo.vo.ComponentTreeVo;
import com.sunsheen.mom.base.source.pojo.vo.SceneUnitDetailsVo;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ResourceLimitDto;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;

import java.io.File;
import java.util.List;

public interface ReconTemplateService {

	Restful findAll(ResourceLimitDto resourceLimitDto);

	Restful<SceneUnitDetailsVo> findById(String id);

	Restful<?> editSceneUnit(String id, String name, String description);

	Restful<List<SceneMetadata>> findAllDetails();

	Restful<?> findByTree(ResourceLimitDto resourceLimitDto);

	/**
	 * 查询所有场景单元
	 * @return
	 */
	Restful findAll();

	/**
	 * 查询场景单元树
	 * @return
	 */
    Restful<?> tree(TreeQueryParams params);

    /**
     * 获取重构候选模板下的外部服务构件
     * @param id
     * @return
     */
    Restful<?> getExternalServiceComponent(String id);

    /**
     * 获取重构候选模板下的通用构件
     * @param id
     * @return
     */
    Restful<?> getCommonComponent(String id);

    /**
     * 导出重构候选模板数据
     * @return
     */
    File export();
}
