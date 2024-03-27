package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.MomBrTbBusi;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.Node;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BusiLogicMapper {
    /**
     * @return com.sunsheen.cn.mombr.entity.pojo.MomBrTbBusi || created at 2023/10/8 14:21
     * @author LQ
     * @Describe 根据ID获取业务逻辑流信息
     * @params [id]
     */
    MomBrTbBusi selectBusiLogicInfoById(@Param("id") String id);

    List<Node> getBusilogicTopologyNodes(@Param("list") List<String> idList);

    List<Edge> getBusilogicTopologyEdges(@Param("list") List<String> idList);

    List<String> getCompBusilogicIdsByBusilogicIds(@Param("list") List<String> idList);
}
