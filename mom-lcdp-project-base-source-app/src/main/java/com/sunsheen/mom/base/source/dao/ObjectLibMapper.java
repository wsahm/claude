package com.sunsheen.mom.base.source.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.sunsheen.mom.base.source.pojo.entity.BusiDocument;
import com.sunsheen.mom.base.source.pojo.entity.BusiDocumentItem;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import com.sunsheen.mom.base.source.pojo.entity.ObjDevc;
import com.sunsheen.mom.base.source.pojo.entity.ObjEnvr;
import com.sunsheen.mom.base.source.pojo.entity.ObjMeth;
import com.sunsheen.mom.base.source.pojo.entity.ObjMetr;
import com.sunsheen.mom.base.source.pojo.entity.ObjRole;

@Mapper
public interface ObjectLibMapper {
    // 下载次数表
    int deleteDownCnt(@Param("list") List<String> idList);

    int downCntPlusOne(@Param("id") String id);

    // 角色库
    Integer selectRoleCount(Map<String, Object> param);

    List<ObjRole> selectRoleMaxVersion(Map<String, Object> param);

    List<ObjRole> selectRole(Map<String, Object> param);

    List<ObjRole> selectRoleAll();

    ObjRole selectRoleById(@Param("id") String id);

    int insertRole(ObjRole objRole);

    int deleteRole(@Param("list") List<String> idList);

    int addObjRoles(@Param("roles") List<ObjRole> roles);

    int updateRole(ObjRole objRole);

    int updateObjRoleMaxVersion(ObjRole role);

    int updateRolePub(Map<String, Object> paramMap);

    List<String> selectRoleStorPathById(@Param("list") List<String> idList);

    // 设备库
    Integer selectDevcCount(Map<String, Object> param);

    List<ObjDevc> selectDevcMaxVersion(Map<String, Object> param);

    List<ObjDevc> selectDevc(Map<String, Object> param);

    List<ObjDevc> selectDevcAll();

    ObjDevc selectDevcById(@Param("id") String id);

    int deleteDevc(List<String> idList);

    int updateDevc(ObjDevc objDevc);

    int updateDevcPub(Map<String, Object> paramMap);

    List<String> selectDevcStorPathById(@Param("list") List<String> idList);

    // 物料库
    Integer selectMetrCount(Map<String, Object> param);

    List<ObjMetr> selectMetrMaxVersion(Map<String, Object> param);

    List<ObjMetr> selectMetr(Map<String, Object> param);

    List<ObjMetr> selectMetrAll();

    ObjMetr selectMetrById(@Param("id") String id);

    int deleteMetr(@Param("list") List<String> idList);

    int updateMetr(ObjMetr objMetr);

    int updateMetrPub(Map<String, Object> paramMap);

    List<String> selectMetrStorPathById(@Param("list") List<String> idList);

    // 方法库
    Integer selectMethCount(Map<String, Object> param);

    List<ObjMeth> selectMethMaxVersion(Map<String, Object> param);

    List<ObjMeth> selectMeth(Map<String, Object> param);

    List<ObjMeth> selectMethAll();

    ObjMeth selectMethById(@Param("id") String id);

    int deleteMeth(List<String> idList);

    int updateMeth(ObjMeth objMeth);

    int updateMethPub(Map<String, Object> paramMap);

    List<String> selectMethStorPathById(@Param("list") List<String> idList);

    // 环境库
    Integer selectEnvrCount(Map<String, Object> param);

    List<ObjEnvr> selectEnvrMaxVersion(Map<String, Object> param);

    List<ObjEnvr> selectEnvr(Map<String, Object> param);

    List<ObjEnvr> selectEnvrAll();

    ObjEnvr selectEnvrById(@Param("id") String id);

    int deleteEnvr(@Param("list") List<String> idList);

    int updateEnvr(ObjEnvr objEnvr);

    int updateEnvrPub(Map<String, Object> paramMap);

    List<String> selectEnvrStorPathById(@Param("list") List<String> idList);


    //拓扑图
    List<Node> getObjRoleTopologyNodes(@Param("roleId") String roleId);

    List<Edge> getObjRoleTopologyEdges(@Param("roleId") String roleId);

    List<Map> getObjRolePermsById(@Param("id") String id);

    List<Map> getDocuList(@Param("id") String id);

    //数据对象
    int updateBusiDocuMaxVersion(BusiDocument busiDocument);

    int addBusiDocus(@Param("docus") List<BusiDocument> docus);

    int addBusiDocuItems(@Param("items") List<BusiDocumentItem> items);

    @Select("select version from objrolemaxversion where role_code=#{code}")
    String getObjRoleMaxVersionByCode(@Param("code") String code);

    @Select("select version from objdatamaxversion where docu_code=#{code}")
    String getObjDataMaxVersionByCode(@Param("code") String code);

    void saveObjRole(@Param("r") ObjRole role);

    void saveObjData(@Param("d") BusiDocument busiDocument);

    List<BusiDocument> findObjDataById(@Param("ids") List<String> id);

    List<ObjRole> findObjRoleByIds(@Param("ids") List<String> id);
}
