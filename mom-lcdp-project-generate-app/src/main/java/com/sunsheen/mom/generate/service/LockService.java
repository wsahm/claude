/**
 *
 */
package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.lock.LockDto;

/**
 * @author zhengfan
 * @date 2025年5月14日
 */
public interface LockService {

	/**
	 * 获取锁
	 * @param projectName
	 * @param code
	 * @param account
	 * @return
	 */
	Restful<LockDto> getLock(String projectName, String code, String account);

	/**
	 * 释放锁
	 * @param projectName
	 * @param code
	 * @param account
	 * @return
	 */
	Restful<Boolean> release(String projectName, String code, String account);

	/**
	 * 延长锁过期时间
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful<Boolean> extend(String projectName, String code);
}
