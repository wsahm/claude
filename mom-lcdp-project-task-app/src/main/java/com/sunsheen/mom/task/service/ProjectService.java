package com.sunsheen.mom.task.service;

import java.util.List;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.pojo.dto.PortalProject;

public interface ProjectService {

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
