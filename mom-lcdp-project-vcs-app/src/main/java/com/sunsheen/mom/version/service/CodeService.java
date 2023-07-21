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
    /**
     * 克隆
     * 
     * @param account
     * @param repository
     * @param isForce
     * @return
     */
    Restful clone(String account, String repository, boolean isForce);
    
    /**
     * 查看冲突详情
     * 
     * @param account
     * @param repository
     * @return
     */
    Restful getConfilict(String account, String repository);
}
