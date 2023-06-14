/**
 * 
 */
package com.sunsheen.mom.generate.test;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import cn.hutool.core.util.XmlUtil;

/**
 * @author zhengfan
 * @Date 2023年6月14日
 * @Type EngineTest
 */
@SpringBootTest
public class EngineTest {
	
	@Test
	public void testXmlUtil() {
		File file = new File("pom.xml");
		//System.out.println(FileUtil.readLines(file, "utf-8"));
		
		//System.out.println(file.exists());
		Document document = XmlUtil.readXML(file);
		Element element = XmlUtil.getRootElement(document);
		
		//System.out.println(element.getTagName());
		Element dependencies = XmlUtil.getElement(element, "dependencies");
		//System.out.println(dependencies.getTagName());
		List<Element> denpendencyList = XmlUtil.getElements(dependencies, "dependency");
		for (Element dependency : denpendencyList) {
			dependencies.removeChild(dependency);
			//System.out.println(dependency.getTextContent());
			System.out.println(XmlUtil.getElement(dependency, "groupId").getTextContent());
		}
		
		XmlUtil.toFile(document, "test.xml");
		
	}

}
