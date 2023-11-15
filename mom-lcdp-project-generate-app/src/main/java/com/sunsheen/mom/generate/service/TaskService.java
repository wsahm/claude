package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;

import java.util.List;

public interface TaskService {

    <T> Restful addTask(List<TaskDto> taskDtos);
}
