package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.Page;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PageMapper {
    /**
     * @return com.sunsheen.cn.mombr.entity.pojo.Page || created at 2023/10/8 14:24
     * @author LQ
     * @Describe 根据ID获取页面信息
     * @params [id]
     */
    Page selectPageInfoById(@Param("id") String id);

    List<Node> getPageTopologyNodes(@Param("list") List<String> idList);

    List<Edge> getPageTopologyEdges(@Param("list") List<String> idList);

    List<String> getCompPageIdsByPageIds(@Param("list") List<String> idList);

    int updatePageMaxVersion(Page page);

    int addPages(@Param("pages") List<Page> pages);

    @Select("select version from pagemaxversion where page_code = #{code}")
    String getMaxVersionByCode(String code);

    void save(@Param("page") Page page);
}
