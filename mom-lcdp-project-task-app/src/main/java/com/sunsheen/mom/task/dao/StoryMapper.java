package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.StoryInfo;
import com.sunsheen.mom.task.pojo.entity.TaskInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface StoryMapper {
    List<StoryInfo> getStoryByCondition(Map<String, Object> param);
    List<TaskInfo> getTaskByStoryId(String storyId);
    int insertStory(StoryInfo storyInfo);
    int updateStory(StoryInfo storyInfo);
    int deleteStory(String storyId);
    List<String> getPreStoryId(String storyId);
}
