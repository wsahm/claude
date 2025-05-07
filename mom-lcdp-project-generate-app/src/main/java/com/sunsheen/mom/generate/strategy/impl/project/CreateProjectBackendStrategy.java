package com.sunsheen.mom.generate.strategy.impl.project;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.TreeNodeDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.utils.OmlUtil;
import com.sunsheen.mom.generate.utils.ProjectUtil;
import com.sunsheen.mom.version.common.pojo.ReposDto;
import org.springframework.context.ApplicationContext;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * 创建后端工程策略
 * @param <T>
 */
public interface CreateProjectBackendStrategy<T extends BaseMetadata> extends CreateProjectStrategy<T> {

    @Override
    default void createDirectoriesAndFiles(ApplicationContext applicationContext, String rootPath, T projectCreateDto) {
        String template = ResourceUtil.readUtf8Str(ProjectConstants.TEMPLATE_CLASSPATH + ProjectConstants.PROJECT_BACKEND_JSON);
        TemplateStrategy templateStrategy = applicationContext.getBean(ProjectConstants.PROJECT_JSON, TemplateStrategy.class);
        template = templateStrategy.replace(template, projectCreateDto);
        TreeNodeDto projectNodeDto = JSON.parseObject(template, TreeNodeDto.class);
        createDirectoriesAndFiles(applicationContext, rootPath, projectNodeDto, projectCreateDto);
        //构造system模块
//        buildSystemJson(rootPath, projectCreateDto.getProjectName());
    }
    @Override
    default void createDirectoriesAndFiles(ApplicationContext applicationContext, String absolutePath, TreeNodeDto projectNodeDto,  T projectCreateDto) {
        // 创建文件夹
        absolutePath = Paths.get(absolutePath, projectNodeDto.getCode()).toString();
        File directory = new File(absolutePath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        // 如果有originalDir属性则复制源目标目录下的文件和文件夹到当前文件夹下
        if (StrUtil.isNotBlank(projectNodeDto.getOriginalDir())) {
//           URL sourceUrl = ResourceUtil.getResource(ProjectConstants.BACKEND_TEMPLATE_CLASSPATH + projectNodeDto.getOriginalDir());
            /*if (Objects.nonNull(sourceUrl)) {
                FileUtil.copyContent(new File(sourceUrl.getPath()), new File(absolutePath), true);
            }*/
            String resourcePath = ProjectConstants.BACKEND_TEMPLATE_CLASSPATH + projectNodeDto.getOriginalDir();
            URL sourceUrl = ResourceUtil.getResource(resourcePath);
            if (Objects.nonNull(sourceUrl)) {
                // 判断是否为 JAR 内资源
                if ("jar".equals(sourceUrl.getProtocol())) {
                    copyJarResourcesManually(resourcePath, absolutePath);
                } else {
                    // 文件系统直接复制
                    FileUtil.copy(sourceUrl.getPath(), absolutePath, true);
                }
            }
        }
        // 创建文件
        for (TreeNodeDto.FileNode fileNode : projectNodeDto.getFiles()) {
            File file = Paths.get(absolutePath, fileNode.getCode()).toFile();
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            InputStream inputStream = ResourceUtil.getStreamSafe(ProjectConstants.BACKEND_TEMPLATE_CLASSPATH + fileNode.getCode());
            if (inputStream != null) {
                String template = IoUtil.read(inputStream, CharsetUtil.CHARSET_UTF_8);
                TemplateStrategy templateStrategy = applicationContext.getBean(fileNode.getCode(), TemplateStrategy.class);
                template = templateStrategy.replace(template, projectCreateDto);
                FileUtil.writeString(template, file, CharsetUtil.CHARSET_UTF_8);
            }
        }
        // 递归创建子文件夹和文件
        for (TreeNodeDto childNode : projectNodeDto.getDirectories()) {
            createDirectoriesAndFiles(applicationContext, absolutePath, childNode, projectCreateDto);
        }
    }
}
