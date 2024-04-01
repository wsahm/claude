package com.sunsheen.mom.generate.service.impl.project;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.story.StoryDto;
import com.sunsheen.mom.generate.pojo.metadata.project.StoryMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.StoryService;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.FileUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class StoryServiceImpl implements StoryService {

    private final GlobalProperties globalProperties;

    private final TaskService taskService;

    private final static String STORY_INFO = "story.info";

    private final String rootPath;

    public StoryServiceImpl(GlobalProperties globalProperties, TaskService taskService) {
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
        this.taskService = taskService;
    }


    @Override
    public Restful create(StoryDto storyDto) {
        String projectName = storyDto.getProjectName();
        File projectFile = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_STORY).toFile();
        if (!projectFile.exists()) {
            projectFile.mkdirs();
        }
        Path path = Paths.get(projectFile.getAbsolutePath(), STORY_INFO);
        FileUtil.writeString(storyDto.getStories(), path);

        //通知任务面板
        
//        taskService.addTask(taskDtos);

        return Restful.builder().msg("故事地图保存成功").build();
    }

    @Override
    public Restful get(String projectName) {
        File file = Paths.get(rootPath, projectName, ProjectConstants.BIZ_PARENT_STORY, STORY_INFO).toFile();
        if (!file.exists()) {
            return Restful.builder().count(Restful.CODE_ERROR).msg("[故事地图]不存在").build();
        }
        List<StoryMetadata> storyMetadataList = FileUtil.readJsonToList(file, StoryMetadata.class);
        return Restful.builder().msg("故事地图读取成功").data(storyMetadataList).build();
    }


}
