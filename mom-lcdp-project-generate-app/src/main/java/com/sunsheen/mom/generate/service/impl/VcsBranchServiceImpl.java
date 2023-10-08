/**
 * 
 */
package com.sunsheen.mom.generate.service.impl;

import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.j2objc.annotations.AutoreleasePool;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsBranchService;
import com.sunsheen.mom.version.common.pojo.BranchListDto;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type VcsBranchServiceImpl
 */
@Service
public class VcsBranchServiceImpl implements VcsBranchService{
	@Autowired
	private RepositoryBranchService repositoryBranchService;
	
	@Autowired
	private GlobalProperties globalProperties;
	
	
	@Override
	public Restful getBranchList(String projectName) {
		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
		Restful<List<BranchListDto>> branchListRestful = repositoryBranchService.getBranchList(projectPath, projectName);
		
		return branchListRestful;
	}

}
