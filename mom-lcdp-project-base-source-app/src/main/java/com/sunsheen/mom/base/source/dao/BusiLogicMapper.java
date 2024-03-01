package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.MomBrTbBusi;
import com.sunsheen.mom.base.source.pojo.entity.Edge;
import com.sunsheen.mom.base.source.pojo.entity.Node;

import java.util.List;

public interface BusiLogicMapper {
    /**
    * 
    * @author LQ
    * @Describe 根据ID获取业务逻辑流信息
    * @params [id]
    * @return com.sunsheen.cn.mombr.entity.pojo.MomBrTbBusi || created at 2023/10/8 14:21 
    *
    */
    MomBrTbBusi selectBusiLogicInfoById(String id);

    List<Node> getBusilogicTopologyNodes(List<String> idList);

    List<Edge> getBusilogicTopologyEdges(List<String> idList);

    List<String> getCompBusilogicIdsByBusilogicIds(List<String> idList);
}
