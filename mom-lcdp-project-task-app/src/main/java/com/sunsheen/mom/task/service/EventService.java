package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface EventService {
    // 根据条件获取活动
    Result getEventByCondition(Map<String, Object> param);
}
