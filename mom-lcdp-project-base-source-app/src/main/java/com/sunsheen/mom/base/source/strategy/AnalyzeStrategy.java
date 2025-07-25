package com.sunsheen.mom.base.source.strategy;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.entity.Resource;

import java.io.File;

/**
 * 入库解析
 */
public interface AnalyzeStrategy {
	Resource putStorage(File file);

	default Resource buildResource(String fileName, String name, String code, String describe) {
		Resource resource = new Resource();
		resource.setId(StrUtil.getPrimaryKey());
		resource.setCode(code);
		resource.setName(name);
		resource.setFileName(fileName);
		resource.setDescription(describe);
		long now = System.currentTimeMillis();
		resource.setCreateTime(now);
		resource.setUpdateTime(now);
		return resource;
	}

	default Resource buildResourceMrc(String fileName, String name, String code, String describe,String content) {
		Resource resource = new Resource();
		resource.setId(StrUtil.getPrimaryKey());
		resource.setCode(code);
		resource.setName(name);
		resource.setFileName(fileName);
		resource.setDescription(describe);
		resource.setMrcJson(content);
		long now = System.currentTimeMillis();
		resource.setCreateTime(now);
		resource.setUpdateTime(now);
		return resource;
	}

	/**
	 * 计算版本
	 *
	 * @return
	 */
	default String version(StorageStrategy storageStrategy, String bucketName, String code, File file) {
		String fileName = file.getName();
		int version = 100; // 使用整数100表示1.00
		boolean flag = false;
		do {
			// 将整数版本号转换为浮点数格式字符串
			String versionStr = String.format("%.2f", version / 100.0);
			boolean isExist = storageStrategy.isObjectExist(bucketName, code, versionStr, fileName);
			if (isExist) {
				File existFile = storageStrategy.getFile(bucketName, code, versionStr, fileName);
				// 如果文件不相同，就使用版本升级
				if (!FileUtil.contentEquals(existFile, file)) {
					flag = true;
				}
			} else {
				flag = false;
			}
			if (flag) {
				version++;
			}
		} while (flag);
		// 最终返回格式化后的版本号字符串
		return String.format("%.2f", version / 100.0);
	}
}
