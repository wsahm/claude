package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.RelateInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface RelateMapper {
    int addRelate(RelateInfo relateInfo);
    List<RelateInfo> getRelate(Map<String, Object> param);
    List<RelateInfo> getRelated(Map<String, Object> param);
}
