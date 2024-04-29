/**
 *
 */
package com.sunsheen.mom.base.source.service;

import java.io.InputStream;
import java.util.List;

/**
 * @author zhengfan
 * @date 2024年4月28日
 */
public interface StorageService {
	void uploadFile(String bucketName, String objectName, InputStream inputStream);
	
	InputStream getObject(String bucketName, String objectName);
	
	void removeFile(String bucketName, String objectName);
	
	void removeFiles(String bucketName, List<String> keys);
	
	boolean isObjectExist(String bucketName, String objectName);
}
