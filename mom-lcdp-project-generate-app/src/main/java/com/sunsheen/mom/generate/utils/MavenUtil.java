/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.XmlUtil;

/**
 * @author zhengfan
 * @date 2025年5月21日
 */
public class MavenUtil {
	public static boolean hasCoordinate(File pomFile, String groupId, String artifactId, String version) {
		try {
			Document doc = XmlUtil.readXML(pomFile);
			Element docuElement = doc.getDocumentElement();
			List<Element> elements = XmlUtil.getElements(XmlUtil.getElement(docuElement, "dependencies"), "dependency");

			for (Element element : elements) {
				String currentVersion = XmlUtil.elementText(element, "version");
				if (StrUtil.isEmpty(currentVersion)) {
					continue;
				}
				String currentGroupId = XmlUtil.elementText(element, "groupId");
				String currentArtifactId = XmlUtil.elementText(element, "artifactId");
				if (currentVersion.startsWith("${")) {
					Element propertiesElement = XmlUtil.getElement(docuElement, "properties");
					currentVersion = XmlUtil.elementText(propertiesElement,
							currentVersion.replace("${", "").replace("}", ""));
				}
				if (groupId.equals(currentGroupId) && artifactId.equals(currentArtifactId)
						&& version.equals(currentVersion)) {
					return true;
				}
			}
			return false;
		} catch (Exception e) {
			throw new RuntimeException("解析 pom.xml 失败", e);
		}
	}

	/**
	 * 查找匹配的dependency元素
	 */
	public static Element findMatchingDependency(Element rootElement, List<Element> dependencies, String groupId,
			String artifactId, String version) {
		for (Element element : dependencies) {
			String currentGroupId = XmlUtil.elementText(element, "groupId");
			String currentArtifactId = XmlUtil.elementText(element, "artifactId");
			String currentVersion = XmlUtil.elementText(element, "version");

			// 处理版本号可能引用properties的情况
			if (StrUtil.isNotEmpty(currentVersion) && currentVersion.startsWith("${")) {
				Element propertiesElement = XmlUtil.getElement(rootElement, "properties");
				String propertyName = currentVersion.replace("${", "").replace("}", "");
				currentVersion = XmlUtil.elementText(propertiesElement, propertyName);
			}

			// 检查是否匹配
			if (groupId.equals(currentGroupId) && artifactId.equals(currentArtifactId)
					&& version.equals(currentVersion)) {
				return element;
			}
		}
		return null;
	}
	
	public static void writeDocumentToFile(Document doc, File outputFile) throws Exception {
		TransformerFactory transformerFactory = TransformerFactory.newInstance();
		Transformer transformer = transformerFactory.newTransformer();

		// 设置输出属性
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
		transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

		// 写入文件
		try (FileOutputStream output = new FileOutputStream(outputFile)) {
			transformer.transform(new DOMSource(doc), new StreamResult(output));
		}
	}
}
