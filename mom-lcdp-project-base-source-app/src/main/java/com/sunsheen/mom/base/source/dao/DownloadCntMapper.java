package com.sunsheen.mom.base.source.dao;

import org.apache.ibatis.annotations.Param;

import java.util.Map;

public interface DownloadCntMapper {
    /**
     * @return int || created at 2023/8/22 15:43
     * @author LQ
     * @Describe 判断是否已经存在此记录
     * @params [libId, libType]
     */
    int isExists(@Param("libId") String libId, @Param("libType") String libType);

    /**
     * @return int || created at 2023/8/22 15:43
     * @author LQ
     * @Describe 新增下载记录
     * @params [libId, libType]
     */
    int addDownCntRecord(@Param("libId") String libId, @Param("libType") String libType);

    /**
     * @return int || created at 2023/8/22 16:40
     * @author LQ
     * @Describe 编辑下载记录的次数
     * @params [libId, libType]
     */
    int editDownCntRecord(@Param("libId") String libId, @Param("libType") String libType);

    /**
     * @return result || created at 2023/10/7 18:06
     * @author WZY
     * @describe 查询下载次数
     * @params paramMap
     */
    Integer selectDownCnt(Map<String, Object> paramMap);
}
