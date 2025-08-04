/**
 *
 */
package com.sunsheen.mom.generate.service.impl.project;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.lock.LockDto;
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
	public Restful<LockDto> getLock(String projectName, String code, String account) {
		LockDto lockDto = lockStrategy.getLock(projectName, code, account, System.currentTimeMillis());
		
		return Restful.<LockDto>builder().data(lockDto).build();
	}

	@Override
	public Restful<Boolean> release(String projectName, String code, String account) {
		boolean isSuccess = lockStrategy.release(projectName, code, account);
		return Restful.<Boolean>builder().data(isSuccess).build();
	}

	@Override
	public Restful<Boolean> extend(String projectName, String code) {
		boolean extend = lockStrategy.extend(projectName, code);
		if (!extend) {
			return Restful.error("锁不存在", false);
		}
		return Restful.okWithData(true);
	}

}
