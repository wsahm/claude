package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.DevCode;
import com.sunsheen.mom.base.source.pojo.entity.LibTdlDevCode;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface DevCodeMapper {
    @MapKey("lang_type_id")
    List<Map<String, Object>> selectLangType();

    List<String> selectDevCodeCorp();

    List<String> searchDevCodeCrop(@Param("corpName") String corpName);

    List<DevCode> selectDevCode(Map<String, Object> paramMap);

    @MapKey("lang_type_id")
    Map<String, Object> selectLangTypeById(@Param("langTypeId") String langTypeId);

    int updateDevCode(Map<String, Object> paramMap);

    LibTdlDevCode selectLibTdlDevCodeIsExist(Map<String, Object> paramMap);

    int insertLibTdlDevCode(LibTdlDevCode libTdlDevCode);

    int submitLibTdlDevCode(Map<String, Object> paramMap);

    LibTdlDevCode selectLibTdlDevCodeById(@Param("id") String id);

    int deleteLibTdlDevCodeById(@Param("list") List<String> idList);

    List<String> selectLibTdlDevCodePathById(@Param("list") List<String> idList);

    List<String> selectDevCodePathById(@Param("list") List<String> idList);

    int deleteDevCode(@Param("list") List<String> idList);
}
