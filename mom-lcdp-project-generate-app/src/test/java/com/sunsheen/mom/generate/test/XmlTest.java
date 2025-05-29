/**
 *
 */
package com.sunsheen.mom.generate.test;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.generate.utils.MavenUtil;

import cn.hutool.core.util.XmlUtil;

/**
 * @author zhengfan
 * @date 2025年5月29日
 */
public class XmlTest {
	
	@Test
	public void Test() throws Exception {
		File file = new File("E:\\mom-work\\mom_project_workspace\\demo\\demo-backend\\pom.xml") ;
		Document document = XmlUtil.parseXml(FileUtil.readString(file));
		MavenUtil.writeDocumentToFile(document, file);
	}

}
