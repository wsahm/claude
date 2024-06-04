package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.entity.Conflict;

import java.util.List;

public interface ConflictService {

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/25 17:00
     * @author LQ
     * @Describe 根据临时ID获取冲突信息列表
     * @params [conflict]
     */
    List<Conflict> getConflictsList(Conflict conflict);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/25 17:00
     * @author LQ
     * @Describe 根据临时ID获取冲突信息列表
     * @params [conflict]
     */
    List<Conflict> getConflictsList(String templibId);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/25 17:00
     * @author LQ
     * @Describe 根据临时ID获取冲突信息列表
     * @params [conflict]
     */
    int inputLibByConflicts(List<Conflict> conflicts);

    /**
     * @return boolean || created at 2023/9/1 10:35
     * @author LQ
     * @Describe 根据临时库ID删除其解析出来的冲突信息
     * @params [templibId]
     */
    boolean delConflictsByTemplibId(String templibId);
}
