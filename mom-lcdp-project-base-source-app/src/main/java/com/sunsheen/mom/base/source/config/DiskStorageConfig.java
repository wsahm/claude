/**
 *
 */
package com.sunsheen.mom.base.source.config;

import java.nio.file.Paths;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.properties.MomBaseSourceProperties;

import cn.hutool.core.io.FileUtil;
import jakarta.annotation.PostConstruct;

/**
 * @author zhengfan
 * @date 2024年4月28日
 */
@Configuration
@ConditionalOnProperty(prefix = "mom", name = "memory", havingValue = BaseSourceConstants.DISK, matchIfMissing = true)
public class DiskStorageConfig {
	private final String uploadPath;
	
	public DiskStorageConfig(MomBaseSourceProperties momBaseSourceProperties) {
		this.uploadPath = momBaseSourceProperties.getUploadPath();
	}

	@PostConstruct
	public void init() {
		mkBucket(BucketLibType.DOMAIN_BUCKET.toString());
		mkBucket(BucketLibType.SCENE_BUCKET.toString());
		mkBucket(BucketLibType.SCENEUNIT_BUCKET.toString());
		
		mkBucket(BucketLibType.ROLE_BUCKET.toString());
		
		mkBucket(BucketLibType.PAGE_BUCKET.toString());
		mkBucket(BucketLibType.PAGECOMP_BUCKET.toString());
		mkBucket(BucketLibType.PAGELOGIC_BUCKET.toString());
		mkBucket(BucketLibType.PAGELOGICCOMP_BUCKET.toString());
		
		mkBucket(BucketLibType.BUSILOGICCOMP_BUCKET.toString());
		mkBucket(BucketLibType.SERVICE_BUCKET.toString());
		mkBucket(BucketLibType.SERVCOMP_BUCKET.toString());
		mkBucket(BucketLibType.BUSILOGIC_BUCKET.toString());
		
		mkBucket(BucketLibType.TEMP_BUCKET.toString());
		
		mkBucket(BucketLibType.DEVICE_BUCKET.toString());
		mkBucket(BucketLibType.MATERIAL_BUCKET.toString());
		mkBucket(BucketLibType.METHOD_BUCKET.toString());
		mkBucket(BucketLibType.ENVIRONMENT_BUCKET.toString());
		mkBucket(BucketLibType.DATA_MODEL.toString());
		
		mkBucket(BucketLibType.USER_ICON_BUCKET.toString());
		mkBucket(BucketLibType.COMP_TYPE_BUCKET.toString());
		mkBucket(BucketLibType.NPM_CODE_BUCKET.toString());
		
		mkBucket(BucketLibType.DATA_BUCKET.toString());
	}
	
	private void mkBucket(String path) {
		FileUtil.mkdir(Paths.get(uploadPath, path).toString());
	}

}
