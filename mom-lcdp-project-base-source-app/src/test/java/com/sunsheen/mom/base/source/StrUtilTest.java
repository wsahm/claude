/**
 *
 */
package com.sunsheen.mom.base.source;

import org.junit.jupiter.api.Test;

import cn.hutool.core.util.StrUtil;

/**
 * @author zhengfan
 * @date 2024年3月22日
 */
public class StrUtilTest {
	
	public static void main(String[] args) {
		System.out.println("DY.S.0000.JHYX.ZYGL.D.PKIA.EESK.DX.D.PKIA.ZDFS.DX.D.JXKO.JONY".length());
		//System.out.println(StrUtil.lastIndexOf("test.data.info.", ".", "test.data.info".length(), false));
	}
	
	@Test
	void replaceAll() {
		String data = "test_1.0.0";
		System.out.println(data.replaceAll("_.*", ""));
	}

}
