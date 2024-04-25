/**
 *
 */
package com.sunsheen.mom.base.source.service;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.Result;
import com.sunsheen.mom.base.source.pojo.dto.SceneUnitListVo;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.entity.TopologyMap;
import com.sunsheen.mom.base.source.pojo.entity.Version;

import cn.hutool.core.lang.tree.Tree;

/**
 * @author zhengfan
 * @date 2024年4月25日
 */
public interface SceneUnitService {
	List<SceneUnit> getSceneUnitsServ(SceneUnitListVo param, int pageInex, int pageSize);

	Result delSceneUnits(List<String> codes);

	List<Tree<Object>> getSceneUnitTree(String condition, String typeId);

	boolean enOrDisable(SceneUnit sceneUnit);

	TopologyMap getUnitTopologyMap(String unitId);

	SceneUnit getUnitInfoById(String unitId);

	Object getLibInfoByTypeAndId(String type, String id);

	List<Map> getObjectListByUnitId(String unitId);

	List<CompPage> getCompPagesByPageId(String pageId);

	List<PageLogic> getPageLogicListByUnitId(String unitId);

	List<Version> getUnitVersionsByUnitCode(String unitCode);

	boolean editUnitNameOrDescByUnitId(SceneUnit sceneUnit);
}
