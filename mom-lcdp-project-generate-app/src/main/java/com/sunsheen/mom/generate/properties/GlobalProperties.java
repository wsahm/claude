package com.sunsheen.mom.generate.properties;

import cn.hutool.core.util.StrUtil;
import cn.hutool.system.SystemUtil;
import com.sunsheen.jfids.das.common.Const;
import com.sunsheen.jfids.das.common.helper.NetHelper;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.File;
import java.nio.file.Paths;

@Data
@ConfigurationProperties(prefix = GlobalProperties.PREFIX)
public class GlobalProperties {

    private static final Logger logger = LoggerFactory.getLogger(GlobalProperties.class);

    /**
     * 自定义配置文件前缀
     */
    public final static String PREFIX = "mom";

    public Gateway gateway;

    private ProjectProperties project;

    private Example example;

    private FileServerProperties fileServer;

    private BaseSourceRepository baseSourceRepository;

    private Docker docker;

    private Registry registry;

    @Data
    public static class Gateway {
        private String url;
    }

    @Data
    public static class Registry {

        private String url;

        private String managerAppId;
    }

    @Data
    public static class Docker {
        private String url;
    }

    @Data
    public static class ProjectProperties {
        private String rootPath;
    }

    @Data
    public static class Example {

        private String rootPath;

        private String projectName;

    }

    @Data
    public static class BaseSourceRepository {

        private String url;

        private String localPath;
    }

    @Data
    public static class FileServerProperties {

        /**
         * 文件服务器,上下问路径地址
         */
        public final static String FILE_SERVER_CONTEXT = "file";

        /**
         * 文件桶
         */
        public final static String BUCKET = "bucket";
        /**
         * 文件桶下文件夹名
         */
        public static final String BUCKET_DEFAULT = "default";
        /**
         * 默认图标库所在位置
         */
        public static final String ICON_DEFAULT = BUCKET + File.separator + BUCKET_DEFAULT;
        /**
         * 默认图标名
         */
        public static final String DEFAULT_ICON_NAME = "default";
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
        /**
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
            if (StrUtil.isEmpty(storePath)) {
                throw new NullPointerException("StorePath is null");
            }
            String path;
            if (SystemUtil.getOsInfo().isMac()) {
                path = macPath;
            } else if (SystemUtil.getOsInfo().isLinux()) {
                path = linuxPath;
            } else if (SystemUtil.getOsInfo().isWindows()) {
                path = windowsPath;
            } else {
                throw new AssertionError("Platform not found !");
            }

            if (StrUtil.isEmpty(path)) {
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
            if (StrUtil.isEmpty(endpointHost)) {
                url.append(Const.PROTOCOL_HTTP).append("://").append(NetHelper.getLocalHost()).append(":")
                        .append(Const.RESTFUL_PORT).append(Const.RESTFUL_PREFIX).append("/")
                        .append(FILE_SERVER_CONTEXT);
            } else {
                url.append(endpointHost);
            }
            String endpointHostUrl = url.toString();
            if (!endpointHostUrl.endsWith("/")) {
                return endpointHostUrl.concat("/");
            }
            return endpointHostUrl;
        }

        /**
         * 获取icon路径
         *
         * @return
         */
        public String getIconPath() {

            if (SystemUtil.getOsInfo().isMac()) {
                return macPath;
            } else if (SystemUtil.getOsInfo().isLinux()) {
                return linuxPath;
            } else if (SystemUtil.getOsInfo().isWindows()) {
                return windowsPath;
            } else {
                throw new AssertionError("Platform not found !");
            }
        }
    }

    @PostConstruct
    public void initBaseSourceRepository() {
        File file = Paths.get(getBaseSourceRepository().getLocalPath()).toFile();
        if (!file.exists() || !file.isDirectory()) {
            if (file.mkdirs()) {
                logger.info("Local base source repository folder created successfully");
            }
        }
    }
}
