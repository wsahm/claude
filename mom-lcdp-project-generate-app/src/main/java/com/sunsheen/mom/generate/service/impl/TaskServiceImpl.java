package com.sunsheen.mom.generate.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.task.ProjectDto;
import com.sunsheen.mom.generate.service.TaskService;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final MomTaskPanelApi momTaskPanelApi;

    public TaskServiceImpl(@Nullable MomTaskPanelApi momTaskPanelApi) {
        this.momTaskPanelApi = momTaskPanelApi;
    }

    @Override
    public <T> Restful addTask(List<TaskDto> taskDtos) {
        // 将内外部服务传入任务面板
        return momTaskPanelApi.addTask(taskDtos).getBody();
    }

    @Override
    public Restful all(String mode) {
        return momTaskPanelApi.all(mode);
    }

    @Override
    public Restful<List<ProjectDto>> search(String account, Integer pageNum, Integer pageSize) {
        return momTaskPanelApi.search(account, pageNum, pageSize);
    }

    @Override
    public Restful getDataByCode(String code) {
        return momTaskPanelApi.code(code);
    }

    @Override
    public Restful add(ProjectDto project) {
        return momTaskPanelApi.add(project);
    }

    @Override
    public Restful update(ProjectDto project) {
        return momTaskPanelApi.update(project);
    }

    @Override
    public Restful del(String code, Boolean recurse) {
        return momTaskPanelApi.del(code, recurse);
    }

    @Override
    public Restful<Boolean> exist(String code) {
        return momTaskPanelApi.exist(code);
    }

    @Override
    public Restful getChildrenCodeList(String code) {
        return momTaskPanelApi.chidrenCode(code);
    }

}
