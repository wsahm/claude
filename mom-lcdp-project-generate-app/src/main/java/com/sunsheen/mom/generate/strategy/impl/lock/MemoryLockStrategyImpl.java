/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.lock;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.LockStrategy;
import com.sunsheen.mom.generate.utils.LockUtil;

import java.util.Objects;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
@Service(ProjectConstants.MEMORY_LOCK)
public class MemoryLockStrategyImpl implements LockStrategy {

	@Override
	public synchronized boolean getLock(String projectName, String code, String account, long timestamp) {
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

	@Override
	public boolean isLocked(String projectName, String code, String account) {
		String exist = LockUtil.get(projectName, code);
		return Objects.nonNull(exist) && exist.equals(account);
	}

	@Override
	public boolean extend(String projectName, String code) {
		return LockUtil.extend(projectName, code);
	}

}
