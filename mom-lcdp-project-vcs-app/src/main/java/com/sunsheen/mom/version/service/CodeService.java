package com.sunsheen.mom.version.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type CodeService
 */
public interface CodeService {
	/**
	 * 拉取
	 * 
	 * @param account
     * @param repository
	 * @return
	 */
    Restful pull(String account, String repository);
    /**
     * 推送
     * 
     * @param account
     * @param repository
     * @param commitMsg
     * @return
     */
    Restful push(String account, String repository, String commitMsg);
}
