package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.Log;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LogMapper {
    List<Log> selectLogByLogLibId(@Param("logLibId") String logLibId);

    int insertLog(Log log);

    int deleteLogByLibId(@Param("list") List<String> idList);

    List<Log> getLogByLibIdAndType(@Param("libId") String libId, @Param("libType") String libType);
}
