/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.generate.pojo.dto.lock.LockDto;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
public class LockUtil {
	public static final String SEPERATOR = "-";
	public static final int LOCK_TIMEOUT = 1000 * 60 * 5;
	/**
	 * key为文件，value为操作者
	 */
	private static final Map<String, String> LOCK_MAP = new ConcurrentHashMap<>();

	/**
	 * key为文件，value为过期时间，防止页面一直打开但未使用
	 */
	private static final Map<String, Long> LOCK_EXPIRE_MAP = new ConcurrentHashMap<>();

	public static void put(String projectName, String code, String account) {
		put(projectName + SEPERATOR + code, account);
	}

	public static synchronized void put(String key, String value) {
		LOCK_MAP.put(key, value);
		LOCK_EXPIRE_MAP.put(key, System.currentTimeMillis() + LOCK_TIMEOUT);
	}

	public static void remove(String projectName, String code) {
		remove(projectName + SEPERATOR + code);
	}

	public static synchronized void remove(String key) {
		LOCK_MAP.remove(key);
		LOCK_EXPIRE_MAP.remove(key);
	}

	public static String get(String projectName, String code) {
		return get(projectName + SEPERATOR + code);
	}

	public static String get(String key) {
		return LOCK_MAP.get(key);
	}

	public static synchronized LockDto getLock(String projectName, String code, String account, long timestamp) {
		String exist = LockUtil.get(projectName, code);
		if (StrUtil.isEmpty(exist) || exist.equals(account)) {
			return new LockDto(account, account, true);
		}
		// 防止一直打开，而不操作
		// 其他人锁到期时间与当前时间比较
		boolean res = !isValid(projectName, code, timestamp);
		
		return new LockDto(exist, account, res);
	}

	/**
	 * 判断锁是否有效
	 * 
	 * @param projectName
	 * @param code
	 * @return
	 */
	public static synchronized boolean isValid(String projectName, String code) {
		long now = System.currentTimeMillis();
		return isValid(projectName, code, now);
	}
	
	/**
	 * 判断锁是否有效
	 * 
	 * @param projectName
	 * @param code
	 * @return
	 */
	public static synchronized boolean isValid(String projectName, String code, long timeStamp) {
		long now = timeStamp;
		long exp = LOCK_EXPIRE_MAP.getOrDefault(projectName + SEPERATOR + code, 0L);
		return exp > now;
	}

	/**
	 * 给锁续时
	 */
	public static synchronized boolean extend(String projectName, String code) {
		String exist = get(projectName, code);
		// 锁不存在返回false
		if (Objects.isNull(exist)) {
			return false;
		}
		// 续时
		LOCK_EXPIRE_MAP.put(projectName + SEPERATOR + code, System.currentTimeMillis() + LOCK_TIMEOUT);
		return true;
	}

}
