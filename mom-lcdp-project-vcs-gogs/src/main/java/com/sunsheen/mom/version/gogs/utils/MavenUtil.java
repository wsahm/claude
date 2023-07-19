/**
 * 
 */
package com.sunsheen.mom.version.gogs.utils;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import org.apache.maven.shared.invoker.DefaultInvocationRequest;
import org.apache.maven.shared.invoker.DefaultInvoker;
import org.apache.maven.shared.invoker.InvocationRequest;
import org.apache.maven.shared.invoker.Invoker;
import org.apache.maven.shared.invoker.InvokerLogger;
import org.apache.maven.shared.invoker.MavenInvocationException;
import org.apache.maven.shared.invoker.PrintStreamLogger;

import com.sunsheen.mom.version.common.constants.MavenDirectoryConstants;

import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年7月17日
 * @Type MavenUtil
 */
public class MavenUtil {
	/**
	 * maven命令
	 * 
	 * @param location
	 * @param mavenHome maven安装地址，不设置为默认地址
	 * @param command
	 */
	public static boolean command(String location, String mavenHome, String... command) {
		InvocationRequest request = new DefaultInvocationRequest();
		// pom.xml地址
		request.setPomFile(new File(location + File.separator + MavenDirectoryConstants.POM_XML));
		// 设置命令
		List<String> goalList = Arrays.asList(command);
		request.setGoals(goalList);

		Invoker invoker = new DefaultInvoker();
		// 设置maven安装地址
		if (CharSequenceUtil.isNotEmpty(mavenHome)) {
			invoker.setMavenHome(new File(mavenHome));
		}

		invoker.setLogger(new PrintStreamLogger(System.err, InvokerLogger.ERROR) {
		});
		invoker.setOutputHandler(s -> System.out.println(s));

		try {
			invoker.execute(request);
		} catch (MavenInvocationException e) {
			e.printStackTrace();
		}

		try {
			if (invoker.execute(request).getExitCode() == 0) {
				return true;
			}
		} catch (MavenInvocationException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	private MavenUtil() {
		throw new IllegalArgumentException("该类不能被实例化");
	}
}
