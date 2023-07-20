package com.sunsheen.mom.version.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryBranchService;
import com.sunsheen.mom.version.service.BranchService;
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
	public Restful createRemoteBranch(String account, String localBranch, String branchName, String repository) {
		
		return repositoryBranchService.create(account, localBranch, branchName, repository);
	}
	
	@Override
	public Restful deleteRemoteBranch(String account, String branchName, String repository) {
		return repositoryBranchService.delete(account, branchName, repository);
	}
	
	@Override
	public Restful getRemoteBranchList(String repository) {
		return repositoryBranchService.getBranchList(repository);
	}
	@Override
	public Restful getCommitHistory(String account, String repository, String branch) {
		return repositoryBranchService.getCommitList(account, repository, branch);
	}
	
	

}
