/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
public interface LogService {
	
	Restful list(String projectName, Integer pageNum, Integer pageSize);

}
