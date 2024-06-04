package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ConflictMapper {

    /**
     * @return int || created at 2023/8/25 11:29
     * @author LQ
     * @Describe 保存冲突信息
     * @params [conflicts]
     */
    int addConflicts(@Param("conflicts") List<Conflict> conflicts, @Param("templibId") String templibId);

    /**
     * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at
     * 2023/8/25 12:36
     * @author LQ
     * @Describe 根据临时库中的ID获取解析的冲突信息列表
     * @params [conflict]
     */
    List<Conflict> getConflictsList(Conflict conflict);

    List<Conflict> getConflictsListByTemplibId(@Param("templibId") String templibId);

    List<Conflict> getConflictsListByTemplibIdAndConfType(@Param("templibId") String templibId, @Param("confType") String confType);

    List<Conflict> getConflictByIds(@Param("ids") String ids);

    int editConflict(Conflict conflict);

    List<Conflict> getSceneConflictsByTempFileId(@Param("templibId") String templibId);

    int delConflictsByTemplibId(@Param("templibId") String templibId);

}
