package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface BranchService {
	Restful deleteRemoteBranch(String branchName, String repository);
}
