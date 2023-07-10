/**
 * 
 */
package com.sunsheen.mom.version.gogs.core;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.redis.core.RedisTemplate;

/**
 * @author zhengfan
 * @Date 2023年7月10日
 * @Type RedisUtil
 */
public class RedisUtil {
	
	/**
	 * 移除key
	 * 
	 * @param redisTemplate
	 * @param key
	 * @return
	 */
	public static Boolean removeKey(RedisTemplate<String, Object> redisTemplate, String key) {
		return redisTemplate.delete(key);
	}
	
	/**
	 * 获取key中所有
	 * 
	 * @param redisTemplate
	 * @param key
	 * @return
	 */
	public static List<Object> getListAll(RedisTemplate<String, Object> redisTemplate, String key) {
		Long end = redisTemplate.opsForList().size(key);
		if (end != null) {
			return redisTemplate.opsForList().range(key, 0,end);
		}
		return new ArrayList<>();
	}
	/**
	 * push list
	 * 
	 * @param <T>
	 * @param redisTemplate
	 * @param key
	 * @param data
	 */
	public static <T> void pushAll(RedisTemplate<String, Object> redisTemplate, String key, List<T> data) {
		redisTemplate.opsForList().leftPushAll(key, data);
	}
	
	
	
	
	private RedisUtil() {
		throw new IllegalArgumentException("该类不能被实例化");
	}
}
