/**
 *
 */
package com.sunsheen.mom.base.source.test;

import javax.xml.xpath.XPathConstants;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;

import cn.hutool.core.thread.lock.NoLock;
import cn.hutool.core.util.XmlUtil;

/**
 * @author zhengfan
 * @date 2024年12月18日
 */
public class XmlTest {

	@Test
	public void test() {
		Document document = XmlUtil.readXML(FileUtil.touch("E:\\lib.xml"));
//		XmlUtil.getNodeByXPath(null, document);
		NodeList nodeList = document.getElementsByTagName("component");
		System.out.println(nodeList.item(0).getAttributes().getNamedItem("name"));
		System.out.println(nodeList.getLength());
	}

}
