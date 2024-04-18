/**
 *
 */
package com.sunsheen.mom.generate.utils;

import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.stereotype.Component;

/**
 * @author zhengfan
 * @date 2024年3月21日
 */
@Component
public class SpringEnvironmentUtil {
	
	private static ConfigurableEnvironment configurableEnvironment = null;
	
	public SpringEnvironmentUtil(ConfigurableEnvironment configurableEnvironment) {
		SpringEnvironmentUtil.configurableEnvironment = configurableEnvironment;
	}
	/**
	 * 获取配置文件值
	 * @param key
	 * @return
	 */
	public static String getProperty(String key) {
		return configurableEnvironment.getProperty(key);
	}
	
	/**
	 * 获取配置文件值，空为默认值
	 * @param key
	 * @param defaultValue
	 * @return
	 */
	public static String getProperty(String key, String defaultValue) {
		return configurableEnvironment.getProperty(key, defaultValue);
	}

}
