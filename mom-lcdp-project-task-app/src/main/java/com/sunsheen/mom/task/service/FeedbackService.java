package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.pojo.entity.FeedbackInfo;
import com.sunsheen.mom.task.utils.Result;

import java.util.List;
import java.util.Map;

public interface FeedbackService {
    // 根据条件查询反馈
    Result getFeedbackByCondition(Map<String, Object> param);
    // 新增反馈
    Result insertFeedback(Map<String, Object> param);
}
