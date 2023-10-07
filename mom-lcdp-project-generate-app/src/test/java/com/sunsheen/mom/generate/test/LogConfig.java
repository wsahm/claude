/**
 * 
 */
package com.sunsheen.mom.generate.test;

import java.io.File;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sunsheen.mom.generate.properties.GlobalProperties;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.FileAppender;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type LogConfig 单独为提交历史创建日志类
 */
@Configuration
public class LogConfig {
	private GlobalProperties globalProperties;

	/**
	 * 构造方法注入
	 * @param globalProperties 不能直接获取内部类ProjectProperties
	 */
	public LogConfig(GlobalProperties globalProperties) {
		this.globalProperties = globalProperties;
	}

	/**
	 * 配置INFO级别的日志
	 * 
	 * @return
	 */
	@Bean
	public Logger commitHistoryLogger() {
		LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
		Logger logger = loggerContext.getLogger("com.sunsheen.mom.generate.INFO");
		logger.setLevel(Level.INFO);

		FileAppender<ILoggingEvent> appender = new FileAppender<>();
		appender.setFile(globalProperties.getProject().getRootPath() + File.separator + "commit-history.log");

		PatternLayoutEncoder encoder = new PatternLayoutEncoder();
		encoder.setPattern("commitTime:%d{yyyy-MM-dd HH:mm:ss} - %msg%n");
		encoder.setContext(loggerContext);
		encoder.start();

		appender.setEncoder(encoder);
		appender.setContext(loggerContext);
		appender.start();

		logger.addAppender(appender);
		return logger;
	}
}
