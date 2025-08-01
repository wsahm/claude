package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface VcsCodeService {
	
	Restful<?> commit(String projectName, String msg, String type);
	
	
	
	Restful<?> push(String projectName, String type);
	
	Restful<?> commitAndPush(String projectName,String msg, String type);

    Restful push(String projectName, String commitMsg, String account);

}
