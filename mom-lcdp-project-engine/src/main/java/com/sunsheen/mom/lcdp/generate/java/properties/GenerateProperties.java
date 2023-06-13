/**
 *
 */
package com.sunsheen.mom.lcdp.generate.java.properties;

import javax.annotation.PostConstruct;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import com.sunsheen.mom.lcdp.generate.java.GenerateConstants;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Data;

/**
 * @author zhengfan
 * @Data 2023年6月6日
 *
 */
@Component
@Data
@ConfigurationProperties(prefix = "mom.generate")
public class GenerateProperties {
	private String savePath;
	private String packageName;
	private String operateUrl;
	
	@PostConstruct
	public void init() {
		String virtualMachinePath = System.getProperty(GenerateConstants.SAVE_PATH);
		if (CharSequenceUtil.isNotEmpty(virtualMachinePath)) {
			savePath = virtualMachinePath;
			return;
		}
		String envPath = System.getenv(GenerateConstants.SAVE_PATH);
		if (CharSequenceUtil.isNotEmpty(envPath)) {
			savePath = envPath;
		}

	}
	
}
