/**
 * 
 */
package com.sunsheen.mom.version.gogs.utils;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type MiscUtils
 */
public class MiscUtils {
	private MiscUtils() {
		throw new IllegalArgumentException("该类不能被实例化");
	}
	
	private static final String REPOSITORY_SUFFIX = ".git";
	
	public static String getGitRemoteRepositoryUrl(String baseUrl, String repository) {
		return baseUrl + repository + REPOSITORY_SUFFIX;
	}
}
