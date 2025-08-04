/**
 *
 */
package com.sunsheen.mom.generate.utils;

import java.io.File;
import java.io.StringWriter;
import java.util.List;

import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.XmlUtil;

/**
 * @author zhengfan
 * @date 2025年5月21日
 */
public class MavenUtil {
	public static boolean hasCoordinate(File pomFile, String groupId, String artifactId, String version) {
		if (StrUtil.isBlank(groupId) || StrUtil.isBlank(artifactId) || StrUtil.isBlank(version)) {
			return true;
		}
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
		if (StrUtil.isBlank(groupId) || StrUtil.isBlank(artifactId) || StrUtil.isBlank(version)) {
			return null;
		}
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
        
        // 禁用自动缩进
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        
        // 先写入 StringWriter
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(doc), new StreamResult(writer));
        
        // 手动调整换行（可选）
        String xmlContent = writer.toString()
            .replaceAll("(?m)^[ \t]*\r?\n", ""); // 删除空行
        FileUtil.writeString(xmlContent, outputFile);
	}
}
