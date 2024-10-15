/**
 *
 */
package com.sunsheen.mom.generate.factory;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.generate.constants.WebConstants;
import com.sunsheen.mom.generate.strategy.OutputCodeStrategy;

import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @date 2024年4月18日
 */
public class WebOutputFactory {
	
	private static final Pattern pattern = Pattern.compile("_(\\w)");

	public static OutputCodeStrategy getCodeStrategy(String projectName, File file) {
		String fileName = file.getName();
		String path = file.getAbsolutePath().replace(File.separator, "/");
		if (fileName.endsWith("index.html") || fileName.endsWith(".eslintrc.js") || fileName.endsWith(".eslintignore")
				|| fileName.endsWith(".stylelintignore") || fileName.endsWith(".stylelintrc.js")) {
			return SpringContextUtil.getBean(WebConstants.DELETE_FILE, OutputCodeStrategy.class);
		} else if (fileName.endsWith("global.scss")) {
			return SpringContextUtil.getBean(WebConstants.GLOBAL_SCSS, OutputCodeStrategy.class);
		} else if (fileName.endsWith("build.json")) {
			return SpringContextUtil.getBean(WebConstants.BUILD_JSON, OutputCodeStrategy.class);
		} else if (fileName.endsWith("package.json")) {
			return SpringContextUtil.getBean(WebConstants.PACKAGE_JSON, OutputCodeStrategy.class);
		} else if (fileName.endsWith("tsconfig.json")) {
			return SpringContextUtil.getBean(WebConstants.TS_CONFIG_JS, OutputCodeStrategy.class);
		} else if (fileName.endsWith("menuConfig.js")) {
			return SpringContextUtil.getBean(WebConstants.MENU_CONFIG, OutputCodeStrategy.class);
		} else if (path.endsWith("src/layouts/BasicLayout/index.jsx")) {
			return SpringContextUtil.getBean(WebConstants.BASE_COMPONENT_JS, OutputCodeStrategy.class);
		} else if (path.endsWith("src/layouts/BasicLayout/components/PageNav/index.jsx")) {
			return SpringContextUtil.getBean(WebConstants.PAGE_NAV_JS, OutputCodeStrategy.class);
		} else if (path.endsWith("routes.js")) {
			return SpringContextUtil.getBean(WebConstants.ROUTER_JS, OutputCodeStrategy.class);
		} else if (path.endsWith(assemblePath(projectName, WebConstants.LOGIN_UPPER_FIRST))) {
			return SpringContextUtil.getBean(WebConstants.LOGIN_PAGE_INFO, OutputCodeStrategy.class);
		} else if (path.endsWith(assemblePath(projectName, WebConstants.MAIN_UPPER_FIRST))) {
			return SpringContextUtil.getBean(WebConstants.MAIN_PAGE_INFO, OutputCodeStrategy.class);
		}
		return null;
	}

	/**
	 * 转换路径格式， 首字母大写，及_后首字母大写
	 * @param projectName
	 * @param code
	 * @return
	 */
	private static String assemblePath(String projectName, String code) {
		projectName = CharSequenceUtil.upperFirst(projectName);
		Matcher matcher = pattern.matcher(projectName);
		StringBuffer item = new StringBuffer();
		while (matcher.find()) {
			matcher.appendReplacement(item, matcher.group(1).toUpperCase());
		}
		matcher.appendTail(item);
		// item.append(code + "/index.jsx");
		String result = getCode(item.toString());
		return result + code +"/index.jsx";
	}
	
	/**
	 * 将连续的大写字母转小写，如： ABC转为Abc
	 * @param str
	 * @return
	 */
	private static String getCode(String str) {
		char[] array = str.toCharArray();
		char[] result = new char[array.length];
		int i = 0;
		int count = 0;
		for (char a: array) {
			if (a >= 'A' && a <= 'Z') {
				if (count != 0) {
					a = Character.toLowerCase(a);
				}
				count++;
			} else {
				count = 0;
			}
			result[i++] = a;
		}
		
		return new String(result);
	}

}
