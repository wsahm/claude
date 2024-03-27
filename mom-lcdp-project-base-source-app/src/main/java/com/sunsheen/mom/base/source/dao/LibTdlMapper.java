package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.LibTdl;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface LibTdlMapper {
    // 临时库
    int insertLibTdl(LibTdl libTdl);

    LibTdl selectLibTdlByFileNameAndCreate(Map<String, Object> paramMap);

    int updateLibTdlById(Map<String, Object> paramMap);

    int submitLibTdl(Map<String, Object> paramMap);

    int deleteLibTdlById(@Param("list") List<String> idList);

    @MapKey("id")
    Map<String, Object> selectLibCode();

    LibTdl selectLibTdlById(@Param("id") String id);

    List<String> selectLibTdlPathById(@Param("list") List<String> idList);
}
