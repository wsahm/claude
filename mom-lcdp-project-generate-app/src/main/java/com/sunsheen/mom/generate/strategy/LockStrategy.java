/**
 *
 */
package com.sunsheen.mom.generate.strategy;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
public interface LockStrategy {

	boolean getLock(String projectName, String code, String account, String timestamp);

	boolean release(String projectName, String code, String account);
}
