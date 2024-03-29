package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.story.StoryDto;

public interface StoryService {
    Restful create(StoryDto storyDto);

    Restful get(String projectName);
}
