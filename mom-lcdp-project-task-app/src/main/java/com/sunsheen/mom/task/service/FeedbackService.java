package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.pojo.entity.FeedbackInfo;
import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface FeedbackService {
    // 根据条件查询反馈
    Result getFeedbackByCondition(Map<String, Object> param);
    // 新增反馈
    Result insertFeedback(Map<String, Object> param);
    // 更新反馈
    Result updateFeedback(FeedbackInfo feedbackInfo);
    // 删除反馈
    Result deleteFeedback(String feedbackId);
    // 根据反馈ID查关联关系
    Result getRelateByFeedbackId(String feedbackId);
}
