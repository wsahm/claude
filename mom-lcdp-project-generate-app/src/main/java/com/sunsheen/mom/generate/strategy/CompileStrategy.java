package com.sunsheen.mom.generate.strategy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.metadata.OmlMetadata;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;

/**
 * 场景,场景单元,页面,页面逻辑流等相关文件编译接口
 */
public interface CompileStrategy<T extends BaseMetadata> {
	
	/**
	 * 编译接口，构造OML文件时使用，用于全局重构
	 */
	OmlMetadata.Reference compile(String path);
	
	/**
	 * 部分编译OML文件
	 * @param path
	 */
	default void update(OmlMetadata omlMetadata, String path) {}

	default List<BaseSourceDownload> downBaseSource(List<BaseSourceDownload> baseSourceDownloads) {
		return null;
	}

	/**
	 * 下载资源
	 */
	default BaseSourceDownload downBaseSource(BaseSourceDownload baseSourceDownload) {
		return null;
	}

	default void loadScene(List<BaseSourceDownload> baseSourceDownloads, String projectName) {
	}

	/**
	 * 加载资源
	 */
	default void loadScene(BaseSourceDownload baseSourceDownload, String projectName, String sceneCode) {
	}

	default void buildMeta(List<BaseSourceDownload> baseSourceDownloads, String projectName, String newCode) {

	}
	
	default ObjectDataMetadata getObjectDataMetadata(String projectName, String sceneCode, String code) {
		return null;
	}
	
	default boolean infoFileExist(String projectName, String sceneCode, String code) {
		return false;
	}
	
	default void delete(String projectName, String sceneCode, String code) {}
	
	/**
	 * 
	 * @param projectName
	 * @param sceneCode  父场景编码
	 * @param newCode    子场景或场景单元编码
	 */
	default void addPermission(String projectName, String sceneCode, String newCode) {}

	default T getMetadata(String path, Class<T> clazz) {
		String content = FileUtil.readString(path, CharsetUtil.CHARSET_UTF_8);
		T metadata = JSON.parseObject(content, clazz);
		return metadata;
	}

	default T analyzeCompMetadata(String json) {
		return null;
	}

}
