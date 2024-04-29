package com.sunsheen.mom.generate.config;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

@Configuration
public class FileServerConfig implements WebMvcConfigurer {


    private final ServerProperties serverProperties;

    private final GlobalProperties globalProperties;

    public FileServerConfig(GlobalProperties globalProperties, ServerProperties serverProperties) {
        this.globalProperties = globalProperties;
        this.serverProperties = serverProperties;
    }


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/" + ProjectConstants.FILE_SERVER_CONTEXT + "/**")
                .addResourceLocations("file:" + globalProperties.getFileServer().getStorePath());
    }

    @PostConstruct
    public void init() throws IOException {
    	initDefaultIconLibrary();
    	initEndPoint();
    }
    
    private void initDefaultIconLibrary() throws IOException {
        // 类路径下图标库说明文件，存储图标文件名列表
        InputStream in = ResourceUtil.getStream(ProjectConstants.ICON_LIBRARY_DESCRIPTION_PATH);
        // 读取后自动关闭
        String data = IoUtil.read(in, StandardCharsets.UTF_8);
        String[] iconNames = data.split("\n");
        // 配置的文件服务器地址
        String iconLibraryPath = globalProperties.getFileServer().getIconPath();
        iconLibraryPath = Paths.get(iconLibraryPath, ProjectConstants.ICON_DEFAULT).toString();

        if (CharSequenceUtil.isEmpty(iconLibraryPath)) {
            throw new NullPointerException("Path is null");
        }

        if (!Paths.get(iconLibraryPath).toFile().exists()) {
            FileUtil.mkdir(iconLibraryPath);
        }

        for (String iconName : iconNames) {
            // 去除空格等
            iconName = iconName.trim();
            // 图标在磁盘上的实际地址
            File iconFile = Paths.get(iconLibraryPath, iconName).toFile();
            if (iconFile.exists()) {
                // 存在跳过，不覆盖，节省性能
                continue;
            }
            try (InputStream iconInputStream = ResourceUtil.getStream(ProjectConstants.ICON_LIBRARY_PATH + iconName);) {
                FileUtil.writeFromStream(iconInputStream, iconFile);
            }
        }

        
    }
    
    private void initEndPoint() {
    	//添加文件系统端点
        String endpointHost = globalProperties.getFileServer().getEndpointHost();
        if (StrUtil.isEmpty(endpointHost)) {
            StringBuffer url = new StringBuffer();
            String gatewayUrl = globalProperties.getGateway().getUrl();
            if (CharSequenceUtil.isNotEmpty(gatewayUrl)) {
            	String result = gatewayUrl + serverProperties.getServlet().getContextPath() + "/" + ProjectConstants.FILE_SERVER_CONTEXT + "/";
            	globalProperties.getFileServer().setEndpointHost(result);
            	return ;
            }
            url.append("http").append("://").append(NetUtil.getLocalhostStr()).append(":").append(serverProperties.getPort())
                    .append(serverProperties.getServlet().getContextPath()).append("/")
                    .append(ProjectConstants.FILE_SERVER_CONTEXT).append("/");
            String endpointHostUrl = url.toString();
            if (!endpointHostUrl.endsWith("/")) {
                endpointHostUrl.concat("/");
            }
            globalProperties.getFileServer().setEndpointHost(endpointHostUrl);
        }
    }
}
