package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final MomTaskPanelApi momTaskPanelApi;


    public TaskServiceImpl(MomTaskPanelApi momTaskPanelApi) {
        this.momTaskPanelApi = momTaskPanelApi;
    }

    @Override
    public <T> Restful addTask(List<TaskDto> taskDtos) {
        //将内外部服务传入任务面板
        return momTaskPanelApi.addTask(taskDtos).getBody();
    }

}
