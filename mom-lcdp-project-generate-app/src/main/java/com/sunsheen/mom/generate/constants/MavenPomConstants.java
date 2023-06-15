/**
 * 
 */
package com.sunsheen.mom.generate.constants;

/**
 * @author zhengfan
 * @Date 2023年6月14日
 * @Type MavenPomConstants
 */
public class MavenPomConstants {
	/**
	 * maven pom文件相关
	 */
	public static final String 	POM_XML = "pom.xml";
	public static final String 	DEPENDENCIES = "dependencies";
	public static final String 	DEPENDENCY = "dependency";
	public static final String 	GROUPID = "groupId";
	public static final String 	ARTIFACTID = "artifactId";
	public static final String 	VERSION = "version";
	public static final String 	CLASSFIER = "classfier";
	
	/**
	 * 格式化相关
	 */
	public static final String TAB_DUPLICATE = "\t\t";
	public static final String LINE_FEED = "\n";
	public static final String LINE_FEED_TAB_THREE = "\n\t\t\t";
	
	private MavenPomConstants() {
		throw new IllegalArgumentException("该常量类不能被实例化");
	}
	
}
