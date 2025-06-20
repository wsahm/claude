/**
 *
 */
package com.sunsheen.mom.generate.strategy;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
public interface LockStrategy {

	boolean getLock(String projectName, String code, String account, long timestamp);

	boolean release(String projectName, String code, String account);

	/**
	 * 校验是否获得锁
	 * @param projectName
	 * @param code
	 * @param account
	 * @return
	 */
	boolean isLocked(String projectName, String code, String account);

	/**
	 * 给锁续时
	 * @param projectName
	 * @param code
	 * @return
	 */
	boolean extend(String projectName, String code);
}
