/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author zhengfan
 * @date 2025年5月14日
 */
public interface LockService {

	Restful<Boolean> getLock(String projectName, String code, String account, String timestamp);

	Restful<Boolean> release(String projectName, String code, String account);

}
