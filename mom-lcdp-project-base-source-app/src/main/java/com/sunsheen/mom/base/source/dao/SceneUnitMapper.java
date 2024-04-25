package com.sunsheen.mom.base.source.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.dto.SceneUnitListVo;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import com.sunsheen.mom.base.source.pojo.entity.ObjRole;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnitLib;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;
import com.sunsheen.mom.base.source.pojo.entity.Version;

public interface SceneUnitMapper {
	@Select("select * from mom_br_tb_unit where unit_code = #{code}")
	List<SceneUnit> getSceneUnitsByCode(@Param("code") String code);
	
    List<ObjRole> getObjRoleByUnit(@Param("unitId") String unitId);

    List<BusiDocument> getObjDataByUnit(@Param("unitId") String unitId);

    List<FuncServ> getObjServByUnit(@Param("unitId") String unitId);

    List<Page> getPageByUnit(@Param("unitId") String unitId);
    
    List<Page> getMaxPageByUnit(@Param("unitId") String unitId);

    List<PageLogic> getPageLogicByUnit(@Param("unitId") String unitId);
    
    List<PageLogic> getMaxPageLogicByUnit(@Param("unitId") String unitId);

    /**
     * @return int || created at 2023/8/30 10:18
     * @author LQ
     * @Describe 批量添加场景单元（页面）
     * @params [sceneUnits]
     */
    int addSceneUnits(@Param("sceneUnits") List<SceneUnit> sceneUnits);

    /**
     * @return int || created at 2023/8/30 10:18
     * @author LQ
     * @Describe 根据最大版本修改场景单元的数据
     * @params [sceneUnit]
     */
    int updateSceneUnitMaxVersion(SceneUnit sceneUnit);

    /**
     * @return java.lang.String || created at 2023/8/30 10:19
     * @author LQ
     * @Describe 根据场景单元物资编码获取最大版本
     * @params [unitCode]
     */
    String getMaxVersionByCode(@Param("unitCode") String unitCode);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.SceneUnit> || created at 2023/8/30 14:43
     * @author LQ
     * @Describe 获取场景单元的数据集
     * @params [condition, type, typeId]
     */
    List<SceneUnit> getSceneUnits(SceneUnitListVo param);

    /**
     * @return int || created at 2023/9/1 9:48
     * @author LQ
     * @Describe 根据物资编码删除场景单元
     * @params [codes]
     */
    int delSceneUnits(@Param("codes") List<String> codes);

    String getDatasByCondition(String condition);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.TreeData> || created at 2023/10/7 14:17
     * @author LQ
     * @Describe 获取场景单元的树
     * @params [domnTypeId]
     */
    List<TreeData> getSceneUnitTree(@Param("nodeId") String nodeId);


    List<TreeData> getSceneUnitTreeByType(@Param("nodeId") String nodeId);

    SceneUnit getUnitInfoById(@Param("unitId") String unitId);

    int enOrDisable(SceneUnit sceneUnit);

    //获取拓扑图的节点
    List<Node> getUnitTopologyNodes(@Param("unitId") String unitId);

    //获取拓扑图的连线
    List<Edge> getUnitTopologyEdges(@Param("unitId") String unitId);

    /**
     * @return java.util.List<java.util.Map> || created at 2023/10/8 14:50
     * @author LQ
     * @Describe 查询与场景单元关联的对象列表
     * @params [unitId]
     */
    List<Map> getObjectListByUnitId(@Param("unitId") String unitId);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Version> || created at 2023/10/8 16:43
     * @author LQ
     * @Describe 根据场景单元code获取场景单元所有版本
     * @params [unitCode]
     */
    List<Version> getUnitVersionsByUnitCode(@Param("unitCode") String unitCode);

    /**
     * @return int || created at 2023/10/8 16:52
     * @author LQ
     * @Describe 根据场景单元ID编辑场景单元的名称或描述信息
     * @params [unitId]
     */
    int editUnitNameOrDescByUnitId(SceneUnit sceneUnit);

    String getStorePathById(@Param("id") String id);

    List<TreeData> getUnitTreeDataBySceneId(@Param("sceneId") String sceneId);
    
    int addUnitLib(SceneUnitLib sceneUnitLib);


}
