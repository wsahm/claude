package com.sunsheen.mom.base.source.dao;

import java.util.Map;

public interface DownloadCntMapper {
    /**
    * 
    * @author LQ
    * @Describe 判断是否已经存在此记录
    * @params [libId, libType]
    * @return int || created at 2023/8/22 15:43 
    *
    */
    int isExists(String libId,String libType);
    /**
    * 
    * @author LQ
    * @Describe 新增下载记录
    * @params [libId, libType]
    * @return int || created at 2023/8/22 15:43 
    *
    */
    int addDownCntRecord(String libId,String libType);
    /**
    * 
    * @author LQ
    * @Describe 编辑下载记录的次数
    * @params [libId, libType]
    * @return int || created at 2023/8/22 16:40
    *
    */
    int editDownCntRecord(String libId,String libType);

    /**
    * @author WZY
    * @describe 查询下载次数
    * @params paramMap
    * @return result || created at 2023/10/7 18:06
    */
    Integer selectDownCnt(Map<String, Object> paramMap);
}
