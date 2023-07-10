package com.sunsheen.mom.version.service.impl;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.service.BranchService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
/**
 * 
 * @author zhengfan
 * @Date 2023年7月7日
 * @Type BranchServiceImpl
 */
@Service
public class BranchServiceImpl implements BranchService {
	@Autowired
	private RepositoryBranchService repositoryBranchService;
	
	@Override
	public Restful deleteRemoteBranch(String account, String branchName, String repository) {
		return repositoryBranchService.delete(account, branchName, repository);
	}
	
	@Override
	public Restful getRemoteBranchList(String repository) {
		return repositoryBranchService.getBranchList(repository);
	}
}
