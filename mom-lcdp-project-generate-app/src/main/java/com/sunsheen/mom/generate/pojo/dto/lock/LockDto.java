/**
 * 
 */
package com.sunsheen.mom.generate.pojo.dto.lock;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2025年8月4日
 * @Author zhengfan
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LockDto {
	/**
	 * 以前持有锁用户
	 */
	private String lockAccount;
	
	/**
	 * 期望获取锁用户
	 */
	private String waitAccount;
	
	/**
	 * 是否成功获取锁
	 */
	private boolean locked;

}
