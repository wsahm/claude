package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import com.sunsheen.mom.generate.pojo.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.BaseSceneDto;
import com.sunsheen.mom.generate.pojo.dto.FlowDataDto;
import com.sunsheen.mom.generate.pojo.dto.object.inservice.InServiceDto;
import com.sunsheen.mom.generate.pojo.dto.object.outservice.OutServiceDto;
import com.sunsheen.mom.generate.service.TaskService;
import com.sunsheen.mom.generate.utils.SceneUtil;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TaskServiceImpl implements TaskService {

    private final MomTaskPanelApi momTaskPanelApi;

    public TaskServiceImpl(MomTaskPanelApi momTaskPanelApi) {
        this.momTaskPanelApi = momTaskPanelApi;
    }

    @Override
    public <T extends BaseSceneDto> Restful addTask(String projectPath, T s) {
        String projectName = Paths.get(projectPath).getFileName().toString();
        Map<String, FlowDataDto> flowDataDtoMap = s.getFlowData();
        List<TaskDto> taskDtos = new ArrayList<>();
        for (String key : flowDataDtoMap.keySet()) {
            FlowDataDto flowDataDto = flowDataDtoMap.get(key);
            List<InServiceDto> inServiceDtos = SceneUtil.readData(InServiceDto.class, flowDataDto, projectPath);
            List<OutServiceDto> outServiceDtos = SceneUtil.readData(OutServiceDto.class, flowDataDto, projectPath);
            for (InServiceDto inServiceDto : inServiceDtos) {
                TaskDto taskDto = new TaskDto();
                taskDto.setTaskTitle(inServiceDto.getAsName());
                taskDto.setProjectId(projectName);
                taskDto.setTaskDescription(inServiceDto.getDescribe());
                taskDtos.add(taskDto);
            }
            for (OutServiceDto outServiceDto : outServiceDtos) {
                TaskDto taskDto = new TaskDto();
                taskDto.setTaskTitle(outServiceDto.getAsName());
                taskDto.setProjectId(projectName);
                taskDto.setTaskDescription(outServiceDto.getDescribe());
                taskDtos.add(taskDto);
            }
        }
        //将内外部服务传入任务面板
        return momTaskPanelApi.addTask(taskDtos).getBody();
    }

}
