/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.LockService;
import com.sunsheen.mom.generate.strategy.LockStrategy;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
@Service
public class LockServiceImpl implements LockService { 
	
	private LockStrategy lockStrategy;
	
	public LockServiceImpl(LockStrategy lockStrategy) {
		this.lockStrategy = lockStrategy;
	}

	@Override
	public Restful<Boolean> getLock(String projectName, String code, String account, String timestamp) {
		boolean isLock = lockStrategy.getLock(projectName, code, account, timestamp);
		return Restful.<Boolean>builder().data(isLock).build();
	}

	@Override
	public Restful<Boolean> release(String projectName, String code, String account) {
		boolean isSuccess = lockStrategy.release(projectName, code, account);
		return Restful.<Boolean>builder().data(isSuccess).build();
	}

}
