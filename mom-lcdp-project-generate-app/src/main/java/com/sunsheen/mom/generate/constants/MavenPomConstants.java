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
	public static final String 	POM_XML = "pom.xml";
	public static final String 	DEPENDENCIES = "dependencies";
	public static final String 	DEPENDENCY = "dependency";
	public static final String 	GROUPID = "groupId";
	public static final String 	ARTIFACTID = "artifactId";
	public static final String 	VERSION = "version";
	public static final String 	CLASSFIER = "classfier";
	
	private MavenPomConstants() {
		throw new IllegalArgumentException("该常量类不能被实例化");
	}
	
}
