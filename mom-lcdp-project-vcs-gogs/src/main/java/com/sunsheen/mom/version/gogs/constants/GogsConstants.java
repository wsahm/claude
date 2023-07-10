/**
 * 
 */
package com.sunsheen.mom.version.gogs.constants;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type GogsConstants
 * gogs api中的常量
 */
public class GogsConstants {
	public static final String BRANCHES = "branches";
	public static final String TOKEN = "token";
	public static final String REPOS = "repos";
	public static final String COMMITS = "commits";
	public static final String SEPERATOR = "/";
	public static final String QUERY = "?";
	public static final String EQUAL = "=";
	
	public static final String CONFLICT_KEY_REDIS = "conflictFiles";
	
	private GogsConstants() {
		throw new IllegalArgumentException("该常量类不能被实例化");
	}
}
