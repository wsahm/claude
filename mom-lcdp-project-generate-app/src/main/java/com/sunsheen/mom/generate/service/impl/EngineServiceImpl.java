/**
 *
 */
package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.XmlUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.EngineConstants;
import com.sunsheen.mom.generate.constants.MavenPomConstants;
import com.sunsheen.mom.generate.helper.GenerateHelper;
import com.sunsheen.mom.generate.pojo.DependencyMetadata;
import com.sunsheen.mom.generate.pojo.JavaMetadata;
import com.sunsheen.mom.generate.pojo.bo.EngineMetadataBo;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.EngineService;
import com.sunsheen.mom.generate.service.ProjectService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zhengfan
 * @Date 2023年6月13日
 * @Type GenerateServiceImpl
 */
@Service
@Slf4j
public class EngineServiceImpl implements EngineService {

    private final GlobalProperties globalProperties;

    private final ProjectService projectService;

    public EngineServiceImpl(GlobalProperties globalProperties, ProjectService projectService) {
        this.globalProperties = globalProperties;
        this.projectService = projectService;
    }

    @Override
    public Restful generateJavaFileToProjectDirectory(EngineMetadataBo engineMetadataBo) {
        try {
            JavaMetadata javaMetadata = engineMetadataBo.getJavaMetadata();
            String projectName = javaMetadata.getProjectName();
            String packageName = javaMetadata.getPackageName();
            String uuid = IdUtil.fastSimpleUUID();

            javaMetadata.setSavePath(javaMetadata.getSavePath() + uuid + File.separator);
            // 生成的java文件
            File file = GenerateHelper.genarateJavaSourceCode(javaMetadata);
            // 存入工程目录
            ProjectOperateDto projectOperateDto = new ProjectOperateDto(convertFileToMultipartFile(file), projectName, EngineConstants.PROJECT_TYPR, projectName, packageName, "update");
            Restful restful = projectService.save(projectOperateDto);
            // 删除临时目录中的文件
            String path = file.getAbsolutePath();
            FileUtil.del(path.substring(0, path.indexOf(uuid) + uuid.length()));
            // 更新pom.xml
            boolean isSuccess = updatePomXml(engineMetadataBo.getDenpendencyMetadatas(), projectName, packageName, javaMetadata.getClassName());
            if ((restful.getCode() == Restful.CODE_OK) && isSuccess) {
                return new Restful(0, "生成成功", 0, "");
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        return new Restful(1, "生成失败", 0, "");
    }

    /**
     * 更新pom.xml
     *
     * @param dependencyMetadatas 依赖列表
     * @param projectName         工程名
     * @param className           类名即业务逻辑名
     * @return
     */
    @SuppressWarnings("static-access")
    private boolean updatePomXml(List<DependencyMetadata> dependencyMetadatas, String projectName, String packageName, String className) {
        try {
            if (CollUtil.isEmpty(dependencyMetadatas)) {
                return true;
            }
            // 文件路径
            String filePath = globalProperties.getProject().getRootPath() + File.separator + projectName + File.separator + MavenPomConstants.POM_XML;
            File file = new File(filePath);
            Document document = XmlUtil.readXML(file);
            Element rootElement = XmlUtil.getRootElement(document);
            // 标识是哪个业务逻辑流引入的
            String purpose = projectName + "." + packageName + "." + className;
            // 找到dependencies标签
            Element dependenciesElement = XmlUtil.getElement(rootElement, MavenPomConstants.DEPENDENCIES);
            // dependency标签列表
            List<Element> dependencyList = XmlUtil.getElements(dependenciesElement, MavenPomConstants.DEPENDENCY);
            for (Element dependencyElement : dependencyList) {
                Element classfierElement = XmlUtil.getElement(dependencyElement, MavenPomConstants.CLASSFIER);
                // Classfier标签为空或其值不是目前的业务逻辑流产生, 可能会出现pom.xml中出现重复的依赖只是classfier不同,trim去除无效字符
                if (classfierElement == null || !purpose.equals(classfierElement.getTextContent().trim())) {
                    continue;
                }
                String groupId = XmlUtil.getElement(dependencyElement, MavenPomConstants.GROUPID).getTextContent().trim();
                String artifactId = XmlUtil.getElement(dependencyElement, MavenPomConstants.ARTIFACTID).getTextContent().trim();
                Element versionElement = XmlUtil.getElement(dependencyElement, MavenPomConstants.VERSION);

                DependencyMetadata originDependency = new DependencyMetadata(groupId, artifactId);
                // 旧数据中依赖在新数据中，更新版本，否则删除
                if (dependencyMetadatas.contains(originDependency)) {
                    DependencyMetadata newDependency = dependencyMetadatas.get(dependencyMetadatas.indexOf(originDependency));
                    versionElement.setTextContent(newDependency.getVersion());
                    dependencyMetadatas.remove(newDependency);
                } else {
                    dependenciesElement.removeChild(dependencyElement);
                }
            }
            // 新增依赖
            for (DependencyMetadata dependencyMetadata : dependencyMetadatas) {
                Element dependencyElement = convertDependencyMetadataToElement(document, dependencyMetadata, purpose);
                dependenciesElement.appendChild(dependencyElement);
            }
            // xml写回
            FileUtil.writeString(formatPomXml(XmlUtil.format(document)), file, "utf-8");
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return false;
    }

    /**
     * 格式化xml
     *
     * @param format xml字符串
     * @return
     */
    private String formatPomXml(String format) {
        Deque<String> stack = new LinkedList<>();
        StringBuilder result = new StringBuilder();
        String[] lines = format.split(MavenPomConstants.LINE_FEED);
        for (String line : lines) {
            if (line.contains(MavenPomConstants.DEPENDENCIES)) {
                if (stack.isEmpty()) {
                    stack.push(line);
                } else {
                    stack.pop();
                }
            }
            // 组装xml
            if (!stack.isEmpty() && CharSequenceUtil.isBlank(line)) {
                continue;
            } else if (line.contains(MavenPomConstants.DEPENDENCY)) {
                result.append(MavenPomConstants.TAB_DUPLICATE).append(line.trim());
            } else {
                result.append(line);
            }
            result.append(MavenPomConstants.LINE_FEED);
        }

        return result.toString();
    }

    /**
     * 将依赖元数据转化为标签
     *
     * @param dependencyMetadata
     * @return
     */
    private static Element convertDependencyMetadataToElement(Document document, DependencyMetadata dependencyMetadata, String purpose) {
        // 定义标签
        Element dependencyElement = document.createElement(MavenPomConstants.DEPENDENCY);
        Element groupElement = document.createElement(MavenPomConstants.GROUPID);
        Element artifactIdElement = document.createElement(MavenPomConstants.ARTIFACTID);
        Element versionElement = document.createElement(MavenPomConstants.VERSION);
        Element classfierElement = document.createElement(MavenPomConstants.CLASSFIER);
        // 设置文本
        groupElement.setTextContent(dependencyMetadata.getGroupId());
        artifactIdElement.setTextContent(dependencyMetadata.getArtifactId());
        versionElement.setTextContent(dependencyMetadata.getVersion());
        classfierElement.setTextContent(purpose);
        // 父子关系
        dependencyElement.appendChild(groupElement);
        dependencyElement.appendChild(artifactIdElement);
        dependencyElement.appendChild(versionElement);
        dependencyElement.appendChild(classfierElement);
        // 设置子标签缩进
        dependencyElement.insertBefore(document.createTextNode(MavenPomConstants.LINE_FEED_TAB_THREE), groupElement);
        dependencyElement.insertBefore(document.createTextNode(MavenPomConstants.LINE_FEED_TAB_THREE), artifactIdElement);
        dependencyElement.insertBefore(document.createTextNode(MavenPomConstants.LINE_FEED_TAB_THREE), versionElement);
        dependencyElement.insertBefore(document.createTextNode(MavenPomConstants.LINE_FEED_TAB_THREE), classfierElement);

        return dependencyElement;
    }

    /**
     * File转换为MultipartFile
     *
     * @param file
     * @return
     * @throws IOException
     */
    private static MultipartFile convertFileToMultipartFile(File file) throws IOException {
        // 创建一个FileItem对象
        FileItem fileItem = new DiskFileItem("file", Files.probeContentType(file.toPath()), false, file.getName(), (int) file.length(), file.getParentFile());
        // 读取文件内容并写入FileItem
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            IoUtil.copy(fileInputStream, fileItem.getOutputStream());
        }

        // 创建一个CommonsMultipartFile对象
        return new CommonsMultipartFile(fileItem);
    }
}
