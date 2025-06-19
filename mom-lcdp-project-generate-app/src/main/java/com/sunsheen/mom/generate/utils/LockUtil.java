/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;

/**
 * @author zhengfan
 * @date 2025年5月8日
 */
public class LockUtil {
	public static final String SEPERATOR = "-";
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

	public static void put(String key, String value) {
		LOCK_MAP.put(key, value);
		LOCK_EXPIRE_MAP.put(key, System.currentTimeMillis() + 30 * 60 * 1000L);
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

	public static synchronized boolean getLock(String projectName, String code, String account, long timestamp) {
		String exist = LockUtil.get(projectName, code);
		if (StrUtil.isEmpty(exist) || exist.equals(account)) {
			return true;
		}
		// 防止一直打开，而不操作
		// 其他人锁到期时间与当前时间比较
		return !isValid(projectName, code, timestamp);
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

}
