/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl.storage;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.properties.MomBaseSourceProperties;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;

/**
 * @author zhengfan
 * @date 2024年4月28日
 */
@Service
@ConditionalOnProperty(prefix = "mom", name = "memory", havingValue = BaseSourceConstants.DISK, matchIfMissing = true)
public class DiskStorageStrategyImpl implements StorageStrategy {
	private String uploadPath;

	public DiskStorageStrategyImpl(MomBaseSourceProperties momBaseSourceProperties) {
		uploadPath = momBaseSourceProperties.getUploadPath();
	}

	@Override
	public void uploadFile(String bucketName, String objectName, InputStream inputStream) {
		File file = FileUtil.touch(Paths.get(uploadPath, bucketName, objectName).toFile());
		FileUtil.writeFromStream(inputStream, file);
	}

	@Override
	public InputStream getObject(String bucketName, String objectName) {
		return IoUtil.toStream(Paths.get(uploadPath, bucketName, objectName).toFile());
	}

	@Override
	public void removeFile(String bucketName, String objectName) {
		FileUtil.del(Paths.get(uploadPath, bucketName, objectName).toFile());
	}

	@Override
	public void removeFiles(String bucketName, List<String> keys) {
		for (String key : keys) {
			FileUtil.del(Paths.get(uploadPath, bucketName, key).toFile());
		}
	}

	@Override
	public boolean isObjectExist(String bucketName, String objectName) {
		File file = Paths.get(uploadPath, bucketName, objectName).toFile();
		return file.exists();
	}

}
