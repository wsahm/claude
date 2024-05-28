package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.EpicInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface EpicMapper {
    List<EpicInfo> getEpicByCondition(Map<String, Object> param);
    int addEpic(EpicInfo epicInfo);
    int deleteEpicById(String epicId);
    int updateEpic(EpicInfo epicInfo);
    List<String> getPreEpicId(String epicId);
}
