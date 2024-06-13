package com.sunsheen.mom.base.source.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.sunsheen.mom.base.source.pojo.entity.CompBusilogic;
import com.sunsheen.mom.base.source.pojo.entity.CompPage;
import com.sunsheen.mom.base.source.pojo.entity.CompPagelogic;
import com.sunsheen.mom.base.source.pojo.entity.CompServ;
import com.sunsheen.mom.base.source.pojo.entity.CompType;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import com.sunsheen.mom.base.source.pojo.entity.TreeData;

@Mapper
public interface CompMapper {

    // 构件类型
    CompType getCompTypeById(@Param("typeId") String typeId);

    // 页面组件
    List<Map> selectCompPageAllMaxVersion();

    List<CompPage> selectCompPageList();

    @MapKey("pid")
    List<Map<String, Object>> selectCompPageTypeCount();

    List<CompPage> selectCompPageMaxVersion(Map<String, Object> paramMap);

    String getMaxVersionPageNodeId();

    List<CompPage> selectCompPageTree(@Param("nodeId") String nodeId);

    int deleteCompPage(@Param("list") List<String> idList);

    Integer selectCompPageMaxVersionCount();

    CompPage selectPageCompInfoById(@Param("id") String id);

    CompPage selectCompPageMaxVersionByCode(@Param("pageCode") String pageCode);

    int updateCompPageMaxVersion(CompPage compPage);

    int addCompPages(@Param("compPages") List<CompPage> compPages);

    int addCompPageRels(@Param("compPages") List<CompPage> compPages);

    List<CompPage> selectCompPageByCode(@Param("pageCode") String pageCode);

    List<CompPage> selectCompPageByCondition(Map<String, Object> paramMap);

    List<CompPage> selectCompPageByPageId(@Param("pageId") String pageId);

    List<String> selectPagePathById(@Param("list") List<String> idLst);

    List<TreeData> getCompPageTreeData(@Param("nodeId") String nodeId);

    int updateCompPageName(Map<String, Object> paramMap);

    int updateCompPageDesc(Map<String, Object> paramMap);

    int updateCompPageNameAndDesc(Map<String, Object> paramMap);

    String getPageCodeByPageId(@Param("pageId") String pageId);

    List<Node> getCompPageTopologyNodes(@Param("compPageId") String compPageId);

    List<Edge> getCompPageTopologyEdges(@Param("compPageId") String compPageId);

    List<String> getPagelogicIdsByCompPageIds(@Param("list") List<String> idList);

    // 构件类型
    CompType selectCompTypeById(@Param("id") String id);

    String getCompTypeNodeIdByGridName(@Param("compGridName") String compGridName);

    List<CompType> selectCompTypeTree(@Param("nodeId") String nodeId);

    List<String> selectSubCompTypeIdById(@Param("id") String id);

    // 页面逻辑流构件
    @MapKey("pagelogic_code")
    List<Map<String, Object>> selectCompPagelogicAllMaxVersion();

    @MapKey("pagelogictp_id")
    List<Map<String, Object>> selectPagelogicTypeCount();

    List<CompPagelogic> selectCompPagelogicMaxVersion(Map<String, Object> paramMap);

    List<CompPagelogic> selectCompPagelogicByCondition(Map<String, Object> paramMap);

    List<CompPagelogic> selectCompPagelogicByCode(@Param("pagelogicCode") String pagelogicCode);

    CompPagelogic selectPageLogicCompInfoById(@Param("id") String id);

    int deleteCompPagelogic(@Param("list") List<String> idList);

    int deleteCompPagelogicByCodes(@Param("codes") List<String> codes);

    int updateCompPagelogicNameAndDesc(Map<String, Object> paramMap);

    int updateCompPagelogicBusiNameAndDesc(Map<String, Object> paramMap);

    int updateCompPagelogicName(Map<String, Object> paramMap);

    int updateCompPagelogicBusiName(Map<String, Object> paramMap);

    int updateCompPagelogicDesc(Map<String, Object> paramMap);

    int updateCompPagelogicBusiDesc(Map<String, Object> paramMap);

    String getPagelogicCodeByPagelogicId(@Param("pagelogicId") String pagelogicId);

    CompPagelogic selectCompPagelogicMaxVersionByCode(@Param("pagelogicCode") String pagelogicCode);

    List<String> selectPagelogicPathById(@Param("list") List<String> idLst);

    int addCompPagelogics(@Param("compPagelogics") List<CompPagelogic> compPagelogics);

    int updateCompPagelogicMaxVersion(CompPagelogic compPagelogic);

    String getPageLogicMaxVersionByCode(@Param("pagelogicCode") String pagelogicCode);

    List<Node> getCompPagelogicTopologyNodes(@Param("compPagelogicId") String compPagelogicId);

    List<Edge> getCompPagelogicTopologyEdges(@Param("compPagelogicId") String compPagelogicId);

    List<String> getServIdsByCompPagelogicIds(@Param("list") List<String> idList);

    // 业务逻辑流构件
    @MapKey("busilogictp_id")
    List<Map<String, Object>> selectBusilogicTypeCount();

    List<CompBusilogic> selectCompBusilogicMaxVersion(Map<String, Object> paramMap);

    List<CompBusilogic> selectCompBusilogicByCondition(Map<String, Object> paramMap);

    List<CompBusilogic> selectCompBusilogicByCode(@Param("busilogicCode") String busilogicCode);

    CompBusilogic selectBusiLogicCompInfoById(@Param("id") String id);

    int deleteCompBusilogic(@Param("list") List<String> idList);

    int updateCompBusilogicNameAndDesc(Map<String, Object> paramMap);

    int updateCompBusilogicBusiNameAndDesc(Map<String, Object> paramMap);

    int updateCompBusilogicName(Map<String, Object> paramMap);

    int updateCompBusilogicBusiName(Map<String, Object> paramMap);

    int updateCompBusilogicDesc(Map<String, Object> paramMap);

    int updateCompBusilogicBusiDesc(Map<String, Object> paramMap);

    String getBusilogicCodeByBusilogicId(@Param("busilogicId") String busilogicId);

    CompBusilogic selectCompBusilogicMaxVersionByCode(@Param("busilogicCode") String busilogicCode);

    List<String> selectBusilogicPathById(@Param("list") List<String> idLst);

    List<Node> getCompBusilogicTopologyNodes(@Param("compBusilogicId") String compBusilogicId);

    List<Edge> getCompBusilogicTopologyEdges(@Param("compBusilogicId") String compBusilogicId);

    // 服务构件
    int addCompServs(@Param("compServs") List<CompServ> compServs);

    @MapKey("servtp_id")
    List<Map<String, Object>> selectServTypeCount();

    List<CompServ> selectCompServMaxVersion(Map<String, Object> paramMap);

    List<CompServ> selectCompServByCondition(Map<String, Object> paramMap);

    List<CompServ> selectCompServByCode(@Param("servCode") String servCode);

    CompServ selectServCompInfoById(@Param("id") String id);

    int deleteCompServ(@Param("list") List<String> idList);

    int updateCompServNameAndDesc(Map<String, Object> paramMap);

    int updateCompServBusiNameAndDesc(Map<String, Object> paramMap);

    int updateCompServName(Map<String, Object> paramMap);

    int updateCompServBusiName(Map<String, Object> paramMap);

    int updateCompServDesc(Map<String, Object> paramMap);

    int updateCompServBusiDesc(Map<String, Object> paramMap);

    int updateCompServMaxVersion(CompServ compServ);

    String getServCodeByServId(@Param("servId") String servId);

    CompServ selectCompServMaxVersionByCode(@Param("servCode") String servCode);

    List<String> selectServPathById(@Param("list") List<String> idLst);

    List<Node> getCompServTopologyNodes(@Param("compServId") String compServId);

    List<Edge> getCompServTopologyEdges(@Param("compServId") String compServId);

    List<String> getBusilogicIdsByCompServIds(@Param("list") List<String> idList);

    // 修改构件类型
    int updateCompTypeMaxVersion(CompType compType);

    // 批量添加构件类型
    int addCompTypes(@Param("compTypes") List<CompType> compTypes);

    void saveCompPage(@Param("d") CompPage compPage);

    List<CompPage> getAllCompPage();
}
