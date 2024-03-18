package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.HotRes;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface HotResMapper {
    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.HotRes> || created at 2023/8/3 14:40
     * @author LQ
     * @Describe 获取热门资源数据
     * @params []
     */
    List<HotRes> getHotResList(@Param("startIndex") int startIndex);
  
    String getResName(@Param("lib_type") String lib_type,@Param("lib_id") String lib_id);
}
