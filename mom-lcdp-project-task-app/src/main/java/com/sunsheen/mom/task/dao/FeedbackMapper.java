package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.FeedbackInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface FeedbackMapper {
    List<FeedbackInfo> getFeedbackByCondition(Map<String, Object> param);
    int insertFeedback(FeedbackInfo feedbackInfo);
    int updateFeedback(FeedbackInfo feedbackInfo);
    int deleteFeedbackById(String feedbackId);
}
