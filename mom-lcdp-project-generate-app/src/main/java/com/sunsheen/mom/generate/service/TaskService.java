package com.sunsheen.mom.generate.service;

import java.util.List;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.task.ProjectDto;

public interface TaskService {

    <T> Restful addTask(List<TaskDto> taskDtos);
    
    Restful all(String mode);

	Restful<List<ProjectDto>> search(String account, Integer pageNum, Integer pageSize);
	
	Restful getDataByCode(String code);

	Restful add(ProjectDto project);

	Restful update(ProjectDto project);

	Restful del(String code, Boolean recurse);

	Restful<Boolean> exist(String code);
	
	Restful getChildrenCodeList(String code);
}
