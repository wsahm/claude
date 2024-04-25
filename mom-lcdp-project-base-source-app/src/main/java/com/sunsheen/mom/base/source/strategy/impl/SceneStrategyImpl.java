/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.SceneMetadata;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
@Service("scene")
public class SceneStrategyImpl implements ComponentStrategy {
	private static final Logger logger = LoggerFactory.getLogger(SceneStrategyImpl.class);
	private final MinIOUtils minIOUtils;

	public SceneStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		return CollUtil.toList(analysisSceneConflict(relativePath, info, filePath));
	}

	private Conflict analysisSceneConflict(String relativePath, String info, String filePath) throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);

		// 获取上传的临时文件中的对应内容并转化为scene对象
		SceneMetadata sceneMetaData = BeanUtil.mapToBean(JSON.parseObject(info), SceneMetadata.class, true,
				CopyOptions.create());
		conflict.setResContent(JSONUtil.toJsonStr(sceneMetaData));
		conflict.setResIml(JSONUtil.toJsonStr(sceneMetaData.getReference()));
		Scene scene = describeToScene(sceneMetaData);
		// 冲突ID
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = scene.getScenStorPath();
		conflict.setResFilepath(minioStorPath);
		// 判断场景的存储对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.SCENE_BUCKET.toString(), minioStorPath)) {
			// 获取库中已存在的场景的内容进行比对
			InputStream is = minIOUtils.getObject(BucketLibType.SCENE_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				Scene sceneTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)), Scene.class,
						true, CopyOptions.create());
				isEq = scene.equals(sceneTarget);
			} else {
				isEq = false;
			}
			conflict.setConfType(
					!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
			conflict.setConfCause(
					!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString() : ConflictType.NORMAL_TEXT.toString());
		} else {
			conflict.setConfType(ConflictType.NOT_FOUND.toString());
			conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
		}
		conflict.setResType(ResLibType.SCENE.toString());
		conflict.setConfVersion(scene.getVersion());
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResId(scene.getScenId());
		return conflict;
	}

	private Scene describeToScene(SceneMetadata baseMetadata) {
		Scene scene = new Scene();
		scene.setScenName(baseMetadata.getMeta().getName());
		scene.setScenCode(baseMetadata.getMeta().getCode());
		scene.setScenDesc(baseMetadata.getMeta().getDescribe());
		scene.setVersion(
				StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion()
						: BaseSourceConstants.INIT_VERSION);
		scene.setScenId(baseMetadata.getMeta().getCode() + "_" + scene.getVersion());
		scene.setScenStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode()
				+ FileSuffixEnum.SCENE + FileEndEnum.INFO);
		scene.setParScenId(baseMetadata.getReference().getBelong());
		scene.setPreScenId(baseMetadata.getReference().getPreScene());
		scene.setDomnId(baseMetadata.getReference().getBelongSubDomain());
		scene.setCreatedBy(baseMetadata.getMeta().getCreator());
		if (baseMetadata.getMeta().getCreateTime() != 0) {
			scene.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(baseMetadata.getMeta().getCreateTime())));
		}
		if (baseMetadata.getMeta().getUpdateTime() != 0) {
			scene.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(baseMetadata.getMeta().getUpdateTime())));
		}
		return scene;
	}
}
