package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface FuncServMapper {
    // 服务库
    Integer selectFuncServCount();
    @MapKey("type_code")
    Map<String, Object> selectFuncServTypeCount();
    List<FuncServ> selectFuncServByCondition(Map<String, Object> paramMap);
    List<String> selectFuncServPathById(List<String> idList);
    String getFuncServCodeByFuncServId(String funcServId);
    List<FuncServ> selectFuncServByCode(String code);
    List<CompServ> selectCompServByFuncServId(String funcServId);
    List<Node> getFuncServTopologyNodes(String funcServId);
    List<Edge> getFuncServTopologyEdges(String funcServId);
    FuncServ selectFuncServMaxVersionByCode(String code);
    int selectFuncServCout(Map param);
    List<FuncServ> selectFuncServ(Map<String, Object> param);
    List<FuncServ> selectFuncServAll();
    FuncServ selectFuncServById(String id);
    int deleteFuncServ(List<String> idList);
    int updateFuncServNameAndDesc(Map<String, Object> paramMap);
    int updateFuncServName(Map<String, Object> paramMap);
    int updateFuncServDesc(Map<String, Object> paramMap);
    int updateFuncServPub(Map<String, Object> paramMap);
    @MapKey("userid")
    List<Map<String, Object>> selectFuncServDev(String libId);
    List<String> selectStorePathById(List<String> idList);
    List<Node> getServiceTopologyNodes(List<String> idList);
    List<Edge> getServiceTopologyEdges(List<String> idList);
    List<String> getCompServIdsByServIds(List<String> idList);

    int updateFuncServMaxVersion(FuncServ service);

    int addFuncServs(List<FuncServ> servs);
}
