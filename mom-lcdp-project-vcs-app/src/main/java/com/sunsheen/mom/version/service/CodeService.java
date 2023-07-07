package com.sunsheen.mom.version.service;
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
	 * @param repository
	 * @return
	 */
    Object pull(String repository);
}
