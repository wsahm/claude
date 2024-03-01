package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.entity.*;

import java.util.List;
import java.util.Map;

public interface SceneUnitMapper {

    List<ObjRole> getObjRoleByUnit(String unitId);

    List<BusiDocument> getObjDataByUnit(String unitId);

    List<FuncServ> getObjServByUnit(String unitId);

    List<Page> getPageByUnit(String unitId);

    List<PageLogic> getPageLogicByUnit(String unitId);
    /**
    * 
    * @author LQ
    * @Describe 批量添加场景单元（页面）
    * @params [sceneUnits]
    * @return int || created at 2023/8/30 10:18 
    *
    */
    int addSceneUnits(List<SceneUnit> sceneUnits);
    /**
    * 
    * @author LQ
    * @Describe 根据最大版本修改场景单元的数据
    * @params [sceneUnit]
    * @return int || created at 2023/8/30 10:18 
    *
    */
    int updateSceneUnitMaxVersion(SceneUnit sceneUnit);
    /**
    * 
    * @author LQ
    * @Describe 根据场景单元物资编码获取最大版本
    * @params [unitCode]
    * @return java.lang.String || created at 2023/8/30 10:19 
    *
    */
    String getMaxVersionByCode(String unitCode);
    /**
    * 
    * @author LQ
    * @Describe 获取场景单元的数据集
    * @params [condition,type,typeId]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.SceneUnit> || created at 2023/8/30 14:43
    *
    */
    List<SceneUnit> getSceneUnits(Map param);
    
    /**
    * 
    * @author LQ
    * @Describe 根据物资编码删除场景单元
    * @params [codes]
    * @return int || created at 2023/9/1 9:48
    *
    */
    int delSceneUnits(List<String> codes);

    String getDatasByCondition(String condition);
    /**
    * 
    * @author LQ
    * @Describe 获取场景单元的树
    * @params [domnTypeId]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.TreeData> || created at 2023/10/7 14:17 
    *
    */
    List<TreeData> getSceneUnitTree(String nodeId);


    List<TreeData> getSceneUnitTreeByType(String nodeId);

    SceneUnit getUnitInfoById(String unitId);

    int enOrDisable(SceneUnit sceneUnit);
    //获取拓扑图的节点
    List<Node> getUnitTopologyNodes(String unitId);
    //获取拓扑图的连线
    List<Edge> getUnitTopologyEdges(String unitId);
    /**
    * 
    * @author LQ
    * @Describe 查询与场景单元关联的对象列表
    * @params [unitId]
    * @return java.util.List<java.util.Map> || created at 2023/10/8 14:50 
    *
    */
    List<Map> getObjectListByUnitId(String unitId);
    /**
    * 
    * @author LQ
    * @Describe 根据场景单元code获取场景单元所有版本
    * @params [unitCode]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.Version> || created at 2023/10/8 16:43 
    *
    */
    List<Version> getUnitVersionsByUnitCode(String unitCode);
    
    /**
    * 
    * @author LQ
    * @Describe 根据场景单元ID编辑场景单元的名称或描述信息
    * @params [unitId]
    * @return int || created at 2023/10/8 16:52
    *
    */
    int editUnitNameOrDescByUnitId(SceneUnit sceneUnit);

    String getStorePathById(String id);

    List<TreeData> getUnitTreeDataBySceneId(String sceneId);



}
