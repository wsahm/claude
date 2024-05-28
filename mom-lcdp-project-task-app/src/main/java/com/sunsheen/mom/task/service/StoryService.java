package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.pojo.entity.StoryInfo;
import com.sunsheen.mom.task.utils.Result;

import java.util.Map;

public interface StoryService {
    // 查询史诗与故事
    Result getEpicAndStoryByCondition(Map<String, Object> param);
    // 根据条件查询故事
    Result getStoryByCondition(Map<String, Object> param);
    // 根据故事id查询关联关系
    Result getRelateByStoryId(String storyId);
    // 根据故事id查询任务
    Result getTaskByStoryId(String storyId);
    // 新增故事
    Result addStory(StoryInfo storyInfo);
    // 修改故事
    Result updateStory(StoryInfo storyInfo);
    // 删除故事
    Result deleteStory(String storyId);
    // 获取前置故事信息
    Result getPreStoryInfo(String storyId);
}
