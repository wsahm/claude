package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.PageLogic;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

@Mapper
public interface PageLogicMapper {
    /**
    *
    * @author LQ
    * @Describe 根据ID获取页面逻辑流信息
    * @params [id]
    * @return com.sunsheen.cn.mombr.entity.pojo.PageLogic || created at 2023/10/8 14:29
    *
    */
    PageLogic selectPageLogicInfoById(@Param("id") String id);
    /**
    *
    * @author LQ
    * @Describe 根据场景单元信息获取页面逻辑流
    * @params [unitId]
    * @return java.util.List<com.sunsheen.cn.mombr.entity.pojo.PageLogic> || created at 2023/10/8 16:13
    *
    */
    List<PageLogic> selectPageLogicListByUnitId(@Param("unitId") String unitId);

    List<Node> getPagelogicTopologyNodes(@Param("list") List<String> idList);

    List<Edge> getPagelogicTopologyEdges(@Param("list") List<String> idList);

    List<String> getCompPagelogicIdsByPagelogicIds(@Param("list") List<String> idList);

    int updatePageLogicMaxVersion(PageLogic pagelogic);

    int addPageLogics(@Param("logics") List<PageLogic> logics);

    @Select("select version from logimaxversion where logi_code = #{code}")
	String getMaxVersionByCode(@Param("code") String code);

    void save(@Param("l") PageLogic logic);

    List<PageLogic> getAllByIdIn(@Param("ids") Collection<String> ids);
}
