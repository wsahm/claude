package com.sunsheen.mom.generate.test;

import com.sunsheen.jfids.das.spring.common.utils.ReUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;

import cn.hutool.core.text.CharSequenceUtil;

import static org.mockito.ArgumentMatchers.intThat;
import static org.mockito.ArgumentMatchers.nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

public class RegexTest {

	@Test
	public void isMatch() {
		String STATELESS_SCENE_CODE_REGULAR = "CJ\\.0\\.0000\\.0000\\.0000\\.0\\.0000\\.0000\\.0\\.0000\\.[A-Z]{4}";
		boolean result = ReUtil.isMatch(STATELESS_SCENE_CODE_REGULAR, "CJ.0.0000.0000.0000.0.0000.0000.0.0000.PEKR");
		System.out.println(result);
	}

	@Test
	public void replace() {
		String input = "oa_genral_test";

		System.out.println(assembleLoginPath(input));

	}

	private String assembleLoginPath(String projectName) {
		projectName = CharSequenceUtil.upperFirst(projectName);
		Pattern pattern = Pattern.compile("_(\\w)");
		Matcher matcher = pattern.matcher(projectName);
		StringBuffer result = new StringBuffer();
		while (matcher.find()) {
			matcher.appendReplacement(result, matcher.group(1).toUpperCase());
		}
		matcher.appendTail(result);
		result.append(ProjectConstants.LOGIN_UPPER_FIRST + "/index.jsx");
		return result.toString();
	}

	@Test
	void replace2() {
		String inputString = "TestNewCICD";
		System.out.println(test(inputString));

	}
	
	String test(String str) {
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
