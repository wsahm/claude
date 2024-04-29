package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface FuncServMapper {
    // 服务库
    Integer selectFuncServCount();

    @MapKey("type_code")
    Map<String, Object> selectFuncServTypeCount();

    List<FuncServ> selectFuncServByCondition(Map<String, Object> paramMap);

    List<String> selectFuncServPathById(@Param("list") List<String> idList);

    String getFuncServCodeByFuncServId(@Param("funcServId") String funcServId);

    List<FuncServ> selectFuncServByCode(@Param("code") String code);

    List<CompServ> selectCompServByFuncServId(@Param("funcServId") String funcServId);

    List<Node> getFuncServTopologyNodes(@Param("funcServId") String funcServId);

    List<Edge> getFuncServTopologyEdges(@Param("funcServId") String funcServId);

    FuncServ selectFuncServMaxVersionByCode(@Param("code") String code);

    int selectFuncServCout(Map param);

    List<FuncServ> selectFuncServ(Map<String, Object> param);

    List<FuncServ> selectFuncServAll();

    FuncServ selectFuncServById(@Param("id") String id);

    int deleteFuncServ(@Param("list") List<String> idList);

    int updateFuncServNameAndDesc(Map<String, Object> paramMap);

    int updateFuncServName(Map<String, Object> paramMap);

    int updateFuncServDesc(Map<String, Object> paramMap);

    int updateFuncServPub(Map<String, Object> paramMap);

    @MapKey("userid")
    List<Map<String, Object>> selectFuncServDev(@Param("libId") String libId);

    List<String> selectStorePathById(@Param("list") List<String> idList);

    List<Node> getServiceTopologyNodes(@Param("list") List<String> idList);

    List<Edge> getServiceTopologyEdges(@Param("list") List<String> idList);

    List<String> getCompServIdsByServIds(@Param("list") List<String> idList);

    int updateFuncServMaxVersion(FuncServ service);

    int addFuncServs(@Param("servs") List<FuncServ> servs);

	@Select("select version from funcservmaxversion where code=#{code}")
	String getMaxVersionByCode(@Param("code") String code);
}
