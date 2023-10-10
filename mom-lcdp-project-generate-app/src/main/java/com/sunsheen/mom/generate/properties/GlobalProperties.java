package com.sunsheen.mom.generate.properties;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.sun.javafx.PlatformUtil;
import com.sunsheen.jfids.das.common.Const;
import com.sunsheen.jfids.das.common.helper.NetHelper;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Arrays;

@Data
@ConfigurationProperties(prefix = GlobalProperties.PREFIX)
public class GlobalProperties {

	private static final Logger logger = LoggerFactory.getLogger(GlobalProperties.class);

	/**
	 * 自定义配置文件前缀
	 */
	public final static String PREFIX = "mom";

	private ProjectProperties project;

	private Example example;

	private FileServerProperties fileServer;

	private BaseSourceRepository baseSourceRepository;

	private Docker docker;

	private Registry registry;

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
		 * 默认图标库所在位置
		 */
		public static final String ICON_DEFAULT = BUCKET  + File.separator +"default";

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
			if (PlatformUtil.isMac()) {
				path = macPath;
			} else if (PlatformUtil.isLinux()) {
				path = linuxPath;
			} else if (PlatformUtil.isWindows()) {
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
			if (PlatformUtil.isMac()) {
				return macPath;
			} else if (PlatformUtil.isLinux()) {
				return linuxPath;
			} else if (PlatformUtil.isWindows()) {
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

	@PostConstruct
	public void initDefaultIconLibarary() throws IOException {
		// 类路径下图标库说明文件，存储图标文件名列表
		InputStream in = ResourceUtil.getStream(ProjectManagerConstants.ICON_LIBRARY_DESCRIPTION_PATH);
		// 读取后自动关闭
		String data = IoUtil.read(in, StandardCharsets.UTF_8);
		String[] iconNames = data.split("\n");
		// 配置的文件服务器地址
		String iconLibraryPath = getFileServer().getIconPath();

		if (CharSequenceUtil.isEmpty(iconLibraryPath)) {
			throw new NullPointerException("Path is null");
		}

		for (String iconName : iconNames) {
			// 去除空格等
			iconName = iconName.trim();
			// 图标在磁盘上的实际地址
			File iconFile = Paths.get(iconLibraryPath, getFileServer().ICON_DEFAULT, iconName).toFile();
			if (iconFile.exists()) {
				// 存在跳过，不覆盖，节省性能
				continue;
			}
			iconFile.createNewFile();
			try (InputStream iconInputStream = ResourceUtil
					.getStream(ProjectManagerConstants.ICON_LIBRARY_PATH + iconName);
					OutputStream out = new FileOutputStream(iconFile);) {
				IoUtil.copy(iconInputStream, out);
			}
		}

	}
}
