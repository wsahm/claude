/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.lock;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.LockStrategy;
import com.sunsheen.mom.generate.utils.LockUtil;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
@Service(ProjectConstants.MEMORY_LOCK)
public class MemoryLockStrategyImpl implements LockStrategy {

	@Override
	public synchronized boolean getLock(String projectName, String code, String account, String timestamp) {
		if (LockUtil.getLock(projectName, code, account, timestamp)) {
			LockUtil.put(projectName, code, account);
			return true;
		}
		return false;
	}

	@Override
	public boolean release(String projectName, String code, String account) {
		LockUtil.remove(projectName, code);
		return true;
	}

}
