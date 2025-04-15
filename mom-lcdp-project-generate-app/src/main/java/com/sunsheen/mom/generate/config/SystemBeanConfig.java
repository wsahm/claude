package com.sunsheen.mom.generate.config;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.HealthEnums;
import com.sunsheen.mom.generate.pojo.metadata.HealthMetadata;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Vector;

@Configuration
public class SystemBeanConfig {

	private final GlobalProperties globalProperties;

	public SystemBeanConfig(GlobalProperties globalProperties) {
		this.globalProperties = globalProperties;
	}

	@Bean(ProjectConstants.ROOT_PATH)
	public String initRootPath() {
		return globalProperties.getProject().getRootPath();
	}

	@Bean(ProjectConstants.BACKEND_PATH)
	public String initBackendPath() {
		return globalProperties.getProject().getBackendPath();
	}

	@Bean("health")
	public Vector<HealthMetadata> health() {
		Vector<HealthMetadata> vector = new Vector<>();
		vector.add(HealthMetadata.builder().code(HealthEnums.PM.name()).name(HealthEnums.PM.getValue()).build());
		vector.add(HealthMetadata.builder().code(HealthEnums.BASE_SERVICE.name())
				.name(HealthEnums.BASE_SERVICE.getValue()).build());
		vector.add(HealthMetadata.builder().code(HealthEnums.TASK_PANEL.name()).name(HealthEnums.TASK_PANEL.getValue())
				.build());
		return vector;
	}
}
