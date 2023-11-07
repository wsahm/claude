package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSceneDto;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.service.ServiceDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.SceneUtil;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TaskServiceImpl implements TaskService {

    private final MomTaskPanelApi momTaskPanelApi;

    private final GlobalProperties globalProperties;

    private final String rootPath;

    public TaskServiceImpl(MomTaskPanelApi momTaskPanelApi, GlobalProperties globalProperties) {
        this.momTaskPanelApi = momTaskPanelApi;
        this.globalProperties = globalProperties;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

    @Override
    public <T extends BaseSceneDto> Restful addTask(String projectName, T s) {
        Path path = Paths.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        Map<String, FlowDataDto> flowDataDtoMap = s.getFlowData();
        List<TaskDto> taskDtos = new ArrayList<>();
        for (String key : flowDataDtoMap.keySet()) {
            FlowDataDto flowDataDto = flowDataDtoMap.get(key);
            List<ServiceDto> serviceDtos = SceneUtil.readData(ServiceDto.class, flowDataDto, path, rootPath);
            for (ServiceDto serviceDto : serviceDtos) {
                TaskDto taskDto = new TaskDto();
                taskDto.setTaskTitle(serviceDto.getName());
                taskDto.setProjectId(projectName);
                taskDto.setTaskDescription(serviceDto.getDescribe());
                taskDtos.add(taskDto);
            }
        }
        //将内外部服务传入任务面板
        return momTaskPanelApi.addTask(taskDtos).getBody();
    }

}
