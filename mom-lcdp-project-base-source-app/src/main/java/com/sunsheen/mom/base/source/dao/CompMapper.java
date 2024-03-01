package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.*;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface CompMapper {

    //构件类型
    CompType getCompTypeById(String typeId);
    // 页面组件
    List<Map> selectCompPageAllMaxVersion();
    List<CompPage> selectCompPageList();
    @MapKey("pid")
    List<Map<String, Object>> selectCompPageTypeCount();
    List<CompPage> selectCompPageMaxVersion(Map<String, Object> paramMap);
    String getMaxVersionPageNodeId();
    List<CompPage> selectCompPageTree(String nodeId);
    int deleteCompPage(List<String> idList);
    Integer selectCompPageMaxVersionCount();
    CompPage selectPageCompInfoById(String id);
    CompPage selectCompPageMaxVersionByCode(String pageCode);
    int updateCompPageMaxVersion(CompPage compPage);
    int addCompPages(List<CompPage> compPages);
    int addCompPageRels(List<CompPage> compPages);
    List<CompPage> selectCompPageByCode(String pageCode);
    List<CompPage> selectCompPageByCondition(Map<String, Object> paramMap);
    List<CompPage> selectCompPageByPageId(String pageId);
    List<String> selectPagePathById(List<String> idLst);
    List<TreeData> getCompPageTreeData(String nodeId);
    int updateCompPageName(Map<String, Object> paramMap);
    int updateCompPageDesc(Map<String, Object> paramMap);
    int updateCompPageNameAndDesc(Map<String, Object> paramMap);
    String getPageCodeByPageId(String pageId);
    List<Node> getCompPageTopologyNodes(String compPageId);
    List<Edge> getCompPageTopologyEdges(String compPageId);
    List<String> getPagelogicIdsByCompPageIds(List<String> idList);

    // 构件类型
    CompType selectCompTypeById(String id);
    String getCompTypeNodeIdByGridName(String compGridName);
    List<CompType> selectCompTypeTree(String nodeId);
    List<String> selectSubCompTypeIdById(String id);

    // 页面逻辑流构件
    @MapKey("pagelogic_code")
    List<Map<String, Object>> selectCompPagelogicAllMaxVersion();
    @MapKey("pagelogictp_id")
    List<Map<String, Object>> selectPagelogicTypeCount();
    List<CompPagelogic> selectCompPagelogicMaxVersion(Map<String, Object> paramMap);
    List<CompPagelogic> selectCompPagelogicByCondition(Map<String, Object> paramMap);
    List<CompPagelogic> selectCompPagelogicByCode(String pagelogicCode);
    CompPagelogic selectPageLogicCompInfoById(String id);
    int deleteCompPagelogic(List<String> idList);
    int deleteCompPagelogicByCodes(List<String> codes);
    int updateCompPagelogicNameAndDesc(Map<String, Object> paramMap);
    int updateCompPagelogicBusiNameAndDesc(Map<String, Object> paramMap);
    int updateCompPagelogicName(Map<String, Object> paramMap);
    int updateCompPagelogicBusiName(Map<String, Object> paramMap);
    int updateCompPagelogicDesc(Map<String, Object> paramMap);
    int updateCompPagelogicBusiDesc(Map<String, Object> paramMap);
    String getPagelogicCodeByPagelogicId(String pagelogicId);
    CompPagelogic selectCompPagelogicMaxVersionByCode(String pagelogicCode);
    List<String> selectPagelogicPathById(List<String> idLst);
    int addCompPagelogics(List<CompPagelogic> compPagelogics);
    int updateCompPagelogicMaxVersion(CompPagelogic compPagelogic);
    String getPageLogicMaxVersionByCode(String pagelogicCode);
    List<Node> getCompPagelogicTopologyNodes(String compPagelogicId);
    List<Edge> getCompPagelogicTopologyEdges(String compPagelogicId);
    List<String> getServIdsByCompPagelogicIds(List<String> idList);

    // 业务逻辑流构件
    @MapKey("busilogictp_id")
    List<Map<String, Object>>selectBusilogicTypeCount();
    List<CompBusilogic> selectCompBusilogicMaxVersion(Map<String, Object> paramMap);
    List<CompBusilogic> selectCompBusilogicByCondition(Map<String, Object> paramMap);
    List<CompBusilogic> selectCompBusilogicByCode(String busilogicCode);
    CompBusilogic selectBusiLogicCompInfoById(String id);
    int deleteCompBusilogic(List<String> idList);
    int updateCompBusilogicNameAndDesc(Map<String, Object> paramMap);
    int updateCompBusilogicBusiNameAndDesc(Map<String, Object> paramMap);
    int updateCompBusilogicName(Map<String, Object> paramMap);
    int updateCompBusilogicBusiName(Map<String, Object> paramMap);
    int updateCompBusilogicDesc(Map<String, Object> paramMap);
    int updateCompBusilogicBusiDesc(Map<String, Object> paramMap);
    String getBusilogicCodeByBusilogicId(String busilogicId);
    CompBusilogic selectCompBusilogicMaxVersionByCode(String busilogicCode);
    List<String> selectBusilogicPathById(List<String> idLst);
    List<Node> getCompBusilogicTopologyNodes(String compBusilogicId);
    List<Edge> getCompBusilogicTopologyEdges(String compBusilogicId);

    // 服务构件
    int addCompServs(List<CompServ> compServs);
    @MapKey("servtp_id")
    List<Map<String, Object>>selectServTypeCount();
    List<CompServ> selectCompServMaxVersion(Map<String, Object> paramMap);
    List<CompServ> selectCompServByCondition(Map<String, Object> paramMap);
    List<CompServ> selectCompServByCode(String servCode);
    CompServ selectServCompInfoById(String id);
    int deleteCompServ(List<String> idList);
    int updateCompServNameAndDesc(Map<String, Object> paramMap);
    int updateCompServBusiNameAndDesc(Map<String, Object> paramMap);
    int updateCompServName(Map<String, Object> paramMap);
    int updateCompServBusiName(Map<String, Object> paramMap);
    int updateCompServDesc(Map<String, Object> paramMap);
    int updateCompServBusiDesc(Map<String, Object> paramMap);
    int updateCompServMaxVersion(CompServ compServ);
    String getServCodeByServId(String servId);
    CompServ selectCompServMaxVersionByCode(String servCode);
    List<String> selectServPathById(List<String> idLst);
    List<Node> getCompServTopologyNodes(String compServId);
    List<Edge> getCompServTopologyEdges(String compServId);
    List<String> getBusilogicIdsByCompServIds(List<String> idList);

    //修改构件类型
    int updateCompTypeMaxVersion(CompType compType);
    //批量添加构件类型
    int addCompTypes(List<CompType> compTypes);
}
