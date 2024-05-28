package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.*;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SceneMapper {
    List<TreeData> selectListByDomain(@Param("domnId") String id);

    /**
     * @return void || created at 2023/7/5 15:50
     * @author LQ
     * @Describe 批量添加场景
     * @params [scenes]
     */
    int addScenes(@Param("scenes") List<Scene> scenes);

    int addSceneDomainRel(@Param("scenes") List<Scene> scenes);

    /**
     * @return int || created at 2023/7/7 18:14
     * @author LQ
     * @Describe 批量修改场景
     * @params [scenes]
     */
    int editScenes(@Param("scenes") List<Scene> scenes);

    /**
     * @return int || created at 2023/7/6 18:09
     * @author LQ
     * @Describe 修改场景
     * @params [scene]
     */
    int editScene(Scene scene);

    /**
     * @return com.sunsheen.cn.mombr.entity.Scene || created at 2023/7/5 15:57
     * @author LQ
     * @Describe 根据场景ID获取场景
     * @params [sceneId]
     */
    Scene getSceneInfoById(@Param("sceneId") String sceneId);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.TreeData> || created at 2023/8/21 10:02
     * @author LQ
     * @Describe 根据域ID获取当前域关联的场景
     * @params [domainId]
     */
    List<TreeData> getSceneListByDomain(@Param("nodeId") String nodeId);

    /**
     * @return java.lang.String || created at 2023/8/21 18:10
     * @author LQ
     * @Describe 根据ID获取文件的存储路径
     * @params [id]
     */
    String getStorePathById(@Param("id") String id);

    String getSubDomainIds(Map params);

    List<Scene> getSceneDatas(Map params);

    /**
     * @return int || created at 2023/8/25 16:52
     * @author WZY
     * @describe 覆盖最大版本场景
     * @params scene
     */
    int updateSceneMaxVersion(Scene scene);


    String getMaxVersionByCode(@Param("scenCode") String scenCode);

    Integer selectSceneMaxVersionCount(Map<String, Object> paramMap);

    String getMaxVersionSceneNodeId(Map<String, Object> paramMap);

    List<TreeData> selectSceneTree(@Param("nodeId") String nodeId);

    List<TreeData> getSceneTree(@Param("nodeId") String nodeId);

    String getDomainTypeId();

    List<DomainType> selectDomainTypeTree(@Param("nodeId") String nodeId);

    List<String> selectScenStorPathById(@Param("list") List<String> idList);

    int deleteScene(@Param("list") List<String> idList);

    int updateScenePub(Map<String, Object> paramMap);

    int updateSceneName(Map<String, Object> paramMap);

    int updateSceneDesc(Map<String, Object> paramMap);

    int updateSceneNameAndDesc(Map<String, Object> paramMap);

    Scene getSceneById(@Param("sceneId") String sceneId);

    List<String> getSubSceneIdList(@Param("id") String id);

    List<String> getSubDomainIdList(@Param("id") String id);

    List<Scene> getSceneListByCondition(Map<String, Object> paramMap);

    List<SceneFlow> getSceneFlowBySceneCode(@Param("sceneCode") String sceneCode);

    List<String> getUnitIdBySceneId(@Param("sceneId") String sceneId);

    @MapKey("lib_type")
    List<Map<String, Object>> getLibTypeCount(@Param("unitIdList") List<String> unitIdList);

    List<String> getLibIdByTypeAndUnitId(Map<String, Object> paramMap);

    String getSceneCodeBySceneId(@Param("sceneId") String sceneId);

    List<Scene> getSceneBySceneCode(@Param("sceneCode") String sceneCode);

    List<TreeData> getSceneTreeByType(@Param("nodeId") String nodeId);

    Scene getMaxVersionSceneByCode(@Param("scenCode") String scenCode);

    int addSceneLib(SceneLib sceneLib);

    /**
     * 根据Id，级联获取场景和它的所有子场景
     *
     * @return 所有子场景的列表
     */
    List<Scene> getAllSubScene(@Param("sceneId") String sceneId);

    void save(@Param("scene") Scene scene);
}
