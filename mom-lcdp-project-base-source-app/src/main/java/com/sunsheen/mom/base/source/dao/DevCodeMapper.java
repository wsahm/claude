package com.sunsheen.mom.base.source.dao;

import com.sunsheen.mom.base.source.pojo.entity.DevCode;
import com.sunsheen.mom.base.source.pojo.entity.LibTdlDevCode;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DevCodeMapper {
    @MapKey("lang_type_id")
    List<Map<String, Object>> selectLangType();
    List<String> selectDevCodeCorp();
    List<String> searchDevCodeCrop(String corpName);
    List<DevCode> selectDevCode(Map<String, Object> paramMap);
    @MapKey("lang_type_id")
    Map<String, Object> selectLangTypeById(String langTypeId);
    int updateDevCode(Map<String, Object> paramMap);
    LibTdlDevCode selectLibTdlDevCodeIsExist(Map<String, Object> paramMap);
    int insertLibTdlDevCode(LibTdlDevCode libTdlDevCode);
    int submitLibTdlDevCode(Map<String, Object> paramMap);
    LibTdlDevCode selectLibTdlDevCodeById(String id);
    int deleteLibTdlDevCodeById(List<String> idList);
    List<String> selectLibTdlDevCodePathById(List<String> idList);
    List<String> selectDevCodePathById(List<String> idList);
    int deleteDevCode(List<String> idList);
}
