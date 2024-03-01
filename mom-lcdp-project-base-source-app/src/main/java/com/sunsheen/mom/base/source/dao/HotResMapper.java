package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.HotRes;

import java.util.List;

public interface HotResMapper {
    /**
    * 
    * @author LQ
    * @Describe 获取热门资源数据
    * @params []
    * @return java.util.List<com.sunsheen.cn.mombr.entity.HotRes> || created at 2023/8/3 14:40
    *
    */
    List<HotRes> getHotResList(int startIndex);
}
