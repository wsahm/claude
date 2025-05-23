package com.sunsheen.mom.generate.service.impl.project;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.story.StoryDto;
import com.sunsheen.mom.generate.pojo.metadata.project.StoryMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.StoryService;
import com.sunsheen.mom.generate.service.TaskService;

import cn.hutool.core.collection.CollUtil;

@Service
public class StoryServiceImpl implements StoryService {

    private final GlobalProperties globalProperties;

    private final TaskService taskService;

    private  static final String STORY_INFO = "story.info";
    
    private static final String STOYP_TYPE = "business_analysis";
    
    private static final String STOYP_KEY = ".story";

    private final String rootPath;

    public StoryServiceImpl(GlobalProperties globalProperties, TaskService taskService) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.taskService = taskService;
    }


    @Override
    public Restful create(StoryDto storyDto) {
        String projectName = storyDto.getProjectName();
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File projectFile = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_STORY).toFile();
        if (!projectFile.exists()) {
            projectFile.mkdirs();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), STORY_INFO);
        FileUtil.writeString(storyDto.getStories(), path);

        //通知任务面板
        notifyTaskPanel(projectName);

        return Restful.builder().msg("故事地图保存成功").build();
    }

    @Override
    public Restful get(String projectName) {
        String frontWork = PathFactory.getProjectWorkPath(rootPath, projectName);
        String frontName = StringFactory.getProjectFrontName(projectName);

        File file = Paths.get(frontWork, frontName, ProjectConstants.BIZ_PARENT_STORY, STORY_INFO).toFile();
        if (!file.exists()) {
            return Restful.builder().count(Restful.CODE_ERROR).msg("[故事地图]不存在").build();
        }
        List<StoryMetadata> storyMetadataList = FileUtil.readJsonToList(file, StoryMetadata.class);
        return Restful.builder().msg("故事地图读取成功").data(storyMetadataList).build();
    }
    
    private void notifyTaskPanel(String projectName) {
    	TaskDto taskDto = assembleTaskDto(projectName);
        taskService.addTask(CollUtil.toList(taskDto));
    }
    
    private TaskDto assembleTaskDto(String projectName) {
    	TaskDto taskDto = new TaskDto();
        taskDto.setProjectName(projectName);
        taskDto.setId(projectName + STOYP_KEY);
        taskDto.setTypeId(STOYP_TYPE);
        taskDto.setTitle(projectName + "业务分析");
        
        return taskDto;
    }


}
