package com.sunsheen.mom.base.source.dao;


import com.sunsheen.mom.base.source.pojo.entity.Conflict;

import java.util.List;

public interface ConflictMapper {

   /**
   * 
   * @author LQ
   * @Describe 保存冲突信息
   * @params [conflicts]
   * @return int || created at 2023/8/25 11:29 
   *
   */
   int addConflicts(List<Conflict> conflicts, String templibId);
   /**
   * 
   * @author LQ
   * @Describe 根据临时库中的ID获取解析的冲突信息列表
   * @params [conflict]
   * @return java.util.List<com.sunsheen.cn.mombr.entity.Conflict> || created at 2023/8/25 12:36
   *
   */
   List<Conflict> getConflictsList(Conflict conflict);

   List<Conflict> getConflictsListByTemplibId(String templibId);

   List<Conflict> getConflictByIds(String ids);

   int editConflict(Conflict conflict);

   List<Conflict> getSceneConflictsByTempFileId(String templibId);

   int delConflictsByTemplibId(String templibId);

}
