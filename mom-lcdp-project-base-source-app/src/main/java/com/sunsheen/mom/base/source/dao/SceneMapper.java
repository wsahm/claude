package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.DomainType;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.entity.SceneFlow;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;
import org.apache.ibatis.annotations.MapKey;

import java.util.List;
import java.util.Map;

public interface SceneMapper {
    /**
    *
    * @author LQ
    * @Describe 批量添加场景
    * @params [scenes]
    * @return void || created at 2023/7/5 15:50
    *
    */
    int addScenes(List<Scene> scenes);

    int addSceneDomainRel(List<Scene> scenes);
    /**
    * 
    * @author LQ
    * @Describe 批量修改场景
    * @params [scenes]
    * @return int || created at 2023/7/7 18:14
    *
    */
    int editScenes(List<Scene> scenes);
    /**
    * 
    * @author LQ
    * @Describe 修改场景
    * @params [scene]
    * @return int || created at 2023/7/6 18:09 
    *
    */
    int editScene(Scene scene);
    /**
    * 
    * @author LQ
    * @Describe 根据场景ID获取场景
    * @params [sceneId]
    * @return com.sunsheen.cn.mombr.entity.Scene || created at 2023/7/5 15:57
    *
    */
    Scene getSceneInfoById(String sceneId);
    
    /**
    * 
    * @author LQ
    * @Describe 根据域ID获取当前域关联的场景
    * @params [domainId]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.TreeData> || created at 2023/8/21 10:02 
    *
    */
    List<TreeData> getSceneListByDomain(String nodeId);
    /**
    * 
    * @author LQ
    * @Describe 根据ID获取文件的存储路径
    * @params [id]
    * @return java.lang.String || created at 2023/8/21 18:10 
    *
    */
    String getStorePathById(String id);

    String getSubDomainIds(Map params);

    List<Scene> getSceneDatas(Map params);

    /**
    * @author WZY
    * @describe 覆盖最大版本场景
    * @params scene
    * @return int || created at 2023/8/25 16:52
    */
    int updateSceneMaxVersion(Scene scene);


    String getMaxVersionByCode(String scenCode);

    Integer selectSceneMaxVersionCount(Map<String, Object> paramMap);

    String getMaxVersionSceneNodeId(Map<String, Object> paramMap);

    List<TreeData> selectSceneTree(String nodeId);
    List<TreeData> getSceneTree(String nodeId);

    String getDomainTypeId();

    List<DomainType> selectDomainTypeTree(String nodeId);

    List<String> selectScenStorPathById(List<String> idList);

    int deleteScene(List<String> idList);

    int updateScenePub(Map<String, Object> paramMap);

    int updateSceneName(Map<String, Object> paramMap);

    int updateSceneDesc(Map<String, Object> paramMap);
    int updateSceneNameAndDesc(Map<String, Object> paramMap);

    Scene getSceneById(String sceneId);

    List<String> getSubSceneIdList(String id);

    List<String> getSubDomainIdList(String id);

    List<Scene> getSceneListByCondition(Map<String, Object> paramMap);

    List<SceneFlow> getSceneFlowBySceneCode(String sceneCode);

    List<String> getUnitIdBySceneId(String sceneId);

    @MapKey("lib_type")
    List<Map<String, Object>> getLibTypeCount(List<String> unitIdList);

    List<String> getLibIdByTypeAndUnitId(Map<String, Object> paramMap);

    String getSceneCodeBySceneId(String sceneId);

    List<Scene> getSceneBySceneCode(String sceneCode);

    List<TreeData> getSceneTreeByType(String nodeId);

    Scene getMaxVersionSceneByCode(String scenCode);
}
