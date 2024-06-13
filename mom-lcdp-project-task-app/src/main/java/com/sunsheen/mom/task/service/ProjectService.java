package com.sunsheen.mom.task.service;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.pojo.dto.PortalProject;
import com.sunsheen.mom.task.pojo.entity.ProjectInfo;
import com.sunsheen.mom.task.utils.Result;

public interface ProjectService {
	// 根据条件查询项目
	Result getProjectByCondition(Map<String, Object> param);
	// 新增项目
	Result insertProject(ProjectInfo projectInfo);
	// 更新项目
	Result updateProject(ProjectInfo projectInfo);
	// 归档项目
	Result archiveProject(String projectId);
	// 删除项目
	Result deleteProjectById(String projectId);

	Restful all(String mode);

	Restful<List<PortalProject>> search(String account, Integer pageNum, Integer pageSize);

	Restful add(PortalProject project);

	Restful update(PortalProject project);

	Restful del(String code, Boolean recurse);

	Restful<Boolean> exist(String code);

	Restful getDataByCode(String code);
	
	Restful<List<PortalProject>> children(String code);
	
	Restful getChildrenCodeList(String code);

}
