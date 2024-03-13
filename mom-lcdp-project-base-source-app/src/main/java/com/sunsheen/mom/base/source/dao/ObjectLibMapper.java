package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ObjectLibMapper {
    // 下载次数表
    int deleteDownCnt(List<String> idList);

    int downCntPlusOne(@Param("id") String id);

    // 角色库
    Integer selectRoleCount(Map<String, Object> param);

    List<ObjRole> selectRoleMaxVersion(Map<String, Object> param);

    List<ObjRole> selectRole(Map<String, Object> param);

    List<ObjRole> selectRoleAll();

    ObjRole selectRoleById(@Param("id") String id);

    int insertRole(ObjRole objRole);

    int deleteRole(List<String> idList);

    int addObjRoles(List<ObjRole> roles);

    int updateRole(ObjRole objRole);

    int updateObjRoleMaxVersion(ObjRole role);

    int updateRolePub(Map<String, Object> paramMap);

    List<String> selectRoleStorPathById(List<String> idList);

    // 设备库
    Integer selectDevcCount(Map<String, Object> param);

    List<ObjDevc> selectDevcMaxVersion(Map<String, Object> param);

    List<ObjDevc> selectDevc(Map<String, Object> param);

    List<ObjDevc> selectDevcAll();

    ObjDevc selectDevcById(@Param("id") String id);

    int deleteDevc(List<String> idList);

    int updateDevc(ObjDevc objDevc);

    int updateDevcPub(Map<String, Object> paramMap);

    List<String> selectDevcStorPathById(List<String> idList);

    // 物料库
    Integer selectMetrCount(Map<String, Object> param);

    List<ObjMetr> selectMetrMaxVersion(Map<String, Object> param);

    List<ObjMetr> selectMetr(Map<String, Object> param);

    List<ObjMetr> selectMetrAll();

    ObjMetr selectMetrById(@Param("id") String id);

    int deleteMetr(List<String> idList);

    int updateMetr(ObjMetr objMetr);

    int updateMetrPub(Map<String, Object> paramMap);

    List<String> selectMetrStorPathById(List<String> idList);

    // 方法库
    Integer selectMethCount(Map<String, Object> param);

    List<ObjMeth> selectMethMaxVersion(Map<String, Object> param);

    List<ObjMeth> selectMeth(Map<String, Object> param);

    List<ObjMeth> selectMethAll();

    ObjMeth selectMethById(@Param("id") String id);

    int deleteMeth(List<String> idList);

    int updateMeth(ObjMeth objMeth);

    int updateMethPub(Map<String, Object> paramMap);

    List<String> selectMethStorPathById(List<String> idList);

    // 环境库
    Integer selectEnvrCount(Map<String, Object> param);

    List<ObjEnvr> selectEnvrMaxVersion(Map<String, Object> param);

    List<ObjEnvr> selectEnvr(Map<String, Object> param);

    List<ObjEnvr> selectEnvrAll();

    ObjEnvr selectEnvrById(@Param("id") String id);

    int deleteEnvr(List<String> idList);

    int updateEnvr(ObjEnvr objEnvr);

    int updateEnvrPub(Map<String, Object> paramMap);

    List<String> selectEnvrStorPathById(List<String> idList);


    //拓扑图
    List<Node> getObjRoleTopologyNodes(@Param("roleId") String roleId);

    List<Edge> getObjRoleTopologyEdges(@Param("roleId") String roleId);

    List<Map> getObjRolePermsById(@Param("id") String id);

    List<Map> getDocuList(@Param("id") String id);

    //数据对象
    int updateBusiDocuMaxVersion(BusiDocument busiDocument);

    int addBusiDocus(List<BusiDocument> docus);

    int addBusiDocuItems(List<BusiDocumentItem> items);

}
