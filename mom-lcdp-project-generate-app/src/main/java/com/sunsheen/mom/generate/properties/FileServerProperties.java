package com.sunsheen.mom.generate.properties;

import com.apple.eio.FileManager;
import com.sun.javafx.PlatformUtil;
import com.sunsheen.jfids.das.common.Const;
import com.sunsheen.jfids.das.common.helper.NetHelper;
import com.sunsheen.mom.generate.constants.GlobalConstants;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.nio.file.Paths;

@Data
@Component
@ConfigurationProperties(prefix = FileServerProperties.PREFIX)
public class FileServerProperties {

    private final Logger logger = LoggerFactory.getLogger(FileManager.class);

    public final static String PREFIX = GlobalConstants.PREFIX + ".share";

    /**
     * 文件桶
     */
    public final static String BUCKET = "book-bucket";
    /**
     * 端点主机
     */
    private String endpointHost;
    /**
     * windows 路径
     */
    private String windowsPath;
    /**
     * linux 路径
     */
    private String linuxPath;
    /*
     * mac 路径
     */
    private String macPath;

    /**
     * 获取存储路径
     *
     * @param storePath 存储路径
     * @return 服务器存储路径
     */
    public String getStorePath(String storePath) {
        if (!StringUtils.hasText(storePath)) {
            throw new NullPointerException("StorePath is null");
        }
        String path;
        if (PlatformUtil.isMac()) {
            path = macPath;
        } else if (PlatformUtil.isLinux()) {
            path = linuxPath;
        } else if (PlatformUtil.isWindows()) {
            path = windowsPath;
        } else {
            throw new AssertionError("Platform not found !");
        }
        if (!StringUtils.hasText(path)) {
            throw new NullPointerException("Path is null");
        }
        File file = Paths.get(path, storePath).toFile();

        if (!file.exists() || !file.isDirectory()) {
            if (file.mkdirs()) {
                logger.info("Temporary folder created successfully");
            }
        }
        return file.getPath().concat(File.separator);
    }

    /**
     * 获取校验后的端点
     *
     * @return 校验后的端点
     */
    public String getEndpointHostUrl() {
        StringBuffer url = new StringBuffer();
        if (!StringUtils.hasText(endpointHost)) {
            url.append(Const.PROTOCOL_HTTP)
                    .append("://")
                    .append(NetHelper.getLocalHost())
                    .append(":")
                    .append(Const.RESTFUL_PORT)
                    .append(Const.RESTFUL_PREFIX)
                    .append("/")
                    .append(GlobalConstants.FILE_SERVER_CONTEXT);
        } else {
            url.append(endpointHost);
        }
        String endpointHostUrl = url.toString();
        if (!endpointHostUrl.endsWith("/")) {
            return endpointHostUrl.concat("/");
        }
        return endpointHostUrl;
    }


    public String getEndpointHost() {
        return endpointHost;
    }

    public void setEndpointHost(String endpointHost) {
        this.endpointHost = endpointHost;
    }

    public String getWindowsPath() {
        return windowsPath;
    }

    public void setWindowsPath(String windowsPath) {
        this.windowsPath = windowsPath;
    }

    public String getLinuxPath() {
        return linuxPath;
    }

    public void setLinuxPath(String linuxPath) {
        this.linuxPath = linuxPath;
    }

    public Logger getLogger() {
        return logger;
    }
}
