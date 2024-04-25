package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.EventInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface EventMapper {
    // 新增事件
    int addEvent(EventInfo eventInfo);
    // 根据条件获取事件
    List<EventInfo> getEventByCondition(Map<String, Object> param);
}
