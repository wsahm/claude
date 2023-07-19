/**
 * 
 */
package com.sunsheen.mom.version.svn.constants;

/**
 * @author zhengfan
 * @Date 2023年7月19日
 * @Type SvnConstants
 */
public class SvnConstants {
	public static final String SEPERATOR = "/";
	public static final String TRUNK = "trunk";
	public static final String BRANCHES = "branches";
	public static final String BRANCHES_S = "branches/";
	public static final String TAGS = "tags";
	public static final String TAGS_S = "tags/";
	public static final String TMP = "tmp";
	
	
	private SvnConstants() {
		throw new IllegalArgumentException("该类不能被实例化");
	}
}
