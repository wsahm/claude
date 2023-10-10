package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.text.CharSequenceUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class FileServerConfig implements WebMvcConfigurer {


    private final GlobalProperties globalProperties;

    public FileServerConfig(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/" + globalProperties.getFileServer().FILE_SERVER_CONTEXT + "/**")
                .addResourceLocations("file:" + globalProperties.getFileServer()
                        .getStorePath(globalProperties.getFileServer().BUCKET));
    }

    @PostConstruct
	public void initDefaultIconLibarary() throws IOException {
		// 类路径下图标库说明文件，存储图标文件名列表
		InputStream in = ResourceUtil.getStream(ProjectManagerConstants.ICON_LIBRARY_DESCRIPTION_PATH);
		// 读取后自动关闭
		String data = IoUtil.read(in, StandardCharsets.UTF_8);
		String[] iconNames = data.split("\n");
		// 配置的文件服务器地址
		String iconLibraryPath = globalProperties.getFileServer().getIconPath();

		if (CharSequenceUtil.isEmpty(iconLibraryPath)) {
			throw new NullPointerException("Path is null");
		}

		for (String iconName : iconNames) {
			// 去除空格等
			iconName = iconName.trim();
			// 图标在磁盘上的实际地址
			File iconFile = Paths.get(iconLibraryPath, globalProperties.getFileServer().ICON_DEFAULT, iconName).toFile();
			if (iconFile.exists()) {
				// 存在跳过，不覆盖，节省性能
				continue;
			}
			iconFile = FileUtil.touch(iconFile);
			try (InputStream iconInputStream = ResourceUtil
					.getStream(ProjectManagerConstants.ICON_LIBRARY_PATH + iconName);
					OutputStream out = new FileOutputStream(iconFile);) {
				IoUtil.copy(iconInputStream, out);
			}
		}

	}
}
