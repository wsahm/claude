/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.lock;

import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.LockStrategy;
import com.sunsheen.mom.generate.utils.LockUtil;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
@Service(ProjectConstants.HTTP_LOCK)
public class HttpLockStrategyImpl implements LockStrategy {

	@Override
	public synchronized boolean  getLock(String projectName, String code, String account) {
		String exist = LockUtil.get(projectName, code);
		if (StrUtil.isEmpty(exist) || exist.equals(account)) {
			LockUtil.put(projectName, code, account);
			return true;
		}
		if (!LockUtil.isValid(projectName, code)) {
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
