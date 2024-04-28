/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;

import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.SceneMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.Scene;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
@Service(BaseSourceConstants.SCENE)
public class SceneStrategyImpl implements ComponentStrategy<Scene> {
	private static final Logger logger = LoggerFactory.getLogger(SceneStrategyImpl.class);
	private final MinIOUtils minIOUtils;

	@Autowired
	private SceneMapper sceneMapper;

	public SceneStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public void inputLib(Conflict conflict, String resType, String minioStorPath, List<Scene> datas,
			Map<String, String> versionMap, DataSourceTransactionManager transactionManager,
			TransactionStatus transactionStatus, String compImg, List<RelEntity>... relsEntities) throws Exception {
		inputSceneLib(conflict, resType, minioStorPath, datas, versionMap, transactionManager, transactionStatus);
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		return CollUtil.toList(analysisSceneConflict(relativePath, info, filePath));
	}

	private void inputSceneLib(Conflict conflict, String resType, String minioStorPath, List<Scene> scenes,
			Map<String, String> versionMap, DataSourceTransactionManager transactionManager,
			TransactionStatus transactionStatus) throws Exception {
		try {
			SceneMetadata sceneMetaData = JSONUtil.toBean(conflict.getResContent(), SceneMetadata.class);
			Scene scene = ConvertUtil.convertSceneMetadataToScene(sceneMetaData);
			String code = scene.getScenCode();
			String originVersion = scene.getVersion();
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				versionMap.put(code, originVersion);
				// 修改数据库信息
				sceneMapper.updateSceneMaxVersion(scene);
				// 删除原来的对象
				minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				String version = sceneMapper.getMaxVersionByCode(code);
				if (CharSequenceUtil.isEmpty(version)) {
					versionMap.put(code, originVersion);
				} else {
					double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
					versionMap.put(code, actualVersion + "");
				}
				scenes.add(scene);
			}
			List<RelEntity> rels = new ArrayList<>();
			if (scene != null && StringUtils.isNotEmpty(scene.getPreScenId())) {
				// 前后置关系
				RelEntity preRel = new RelEntity();
				preRel.setPreId(scene.getPreScenId());
				preRel.setAfterId(scene.getScenId());
				preRel.setIsUpdw("N");
				preRel.setCompType(ResLibType.SCENE.toString());
				preRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO.toString(),
						FileEndEnum.RELATIONSHIP.toString()));
				rels.add(preRel);
			}
			if (scene != null && StringUtils.isNotEmpty(scene.getParScenId())) {
				// 父子关系
				RelEntity parentRel = new RelEntity();
				parentRel.setPreId(scene.getParScenId());
				parentRel.setAfterId(scene.getScenId());
				parentRel.setIsUpdw("Y");
				parentRel.setCompType(ResLibType.SCENE.toString());
				parentRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO.toString(),
						FileEndEnum.RELATIONSHIP.toString()));
				rels.add(parentRel);
			}
			if (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString())) {
				minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString());
			}
			// 上传info文件内容
			minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
					new ByteArrayInputStream(JSONUtil.toJsonStr(scene).getBytes()));
			// 上传iml文件内容
			minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
			// 上传src文件内容（源文件）
			minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			throw new TransactionalException("场景入库发生异常：" + e.getMessage());
		}
	}

	private Conflict analysisSceneConflict(String relativePath, String info, String filePath) throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		// 获取上传的临时文件中的对应内容并转化为scene对象
		SceneMetadata sceneMetaData = JSONUtil.toBean(info, SceneMetadata.class);
		conflict.setResContent(info);
		conflict.setResIml(JSONUtil.toJsonStr(sceneMetaData.getReference()));
		Scene scene = ConvertUtil.convertSceneMetadataToScene(sceneMetaData);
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

	/*
	 * private void inputSceneLib(Conflict conflict, String resType, String
	 * minioStorPath, List<Scene> scenes, Map<String, String> versionMap,
	 * DataSourceTransactionManager transactionManager, TransactionStatus
	 * transactionStatus) throws Exception { try { SceneMetadata sceneMetaData =
	 * BeanUtil.mapToBean(JSON.parseObject(conflict.getResContent()),
	 * SceneMetadata.class, true, CopyOptions.create()); Scene scene =
	 * ConvertUtil.describeToScene(sceneMetaData); String code =
	 * scene.getScenCode(); String originVersion = scene.getVersion(); // 覆盖 if
	 * (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) { versionMap.put(code,
	 * originVersion); // 修改数据库信息 sceneMapper.updateSceneMaxVersion(scene); //
	 * 删除原来的对象
	 * minIOUtils.removeFile(BucketLibType.getByContainsValue(resType).toString(),
	 * minioStorPath); // 创建新版本 } else if
	 * (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) { String version =
	 * sceneMapper.getMaxVersionByCode(code); if (CharSequenceUtil.isEmpty(version))
	 * { versionMap.put(code, originVersion); } else { double actualVersion =
	 * Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
	 * versionMap.put(code, actualVersion + ""); } scenes.add(scene); }
	 * List<RelEntity> rels = new ArrayList<>(); if (scene != null &&
	 * StringUtils.isNotEmpty(scene.getPreScenId())) { // 前后置关系 RelEntity preRel =
	 * new RelEntity(); preRel.setPreId(scene.getPreScenId());
	 * preRel.setAfterId(scene.getScenId()); preRel.setIsUpdw("N");
	 * preRel.setCompType(ResLibType.SCENE.toString());
	 * preRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO.
	 * toString(), FileEndEnum.RELATIONSHIP.toString())); rels.add(preRel); } if
	 * (scene != null && StringUtils.isNotEmpty(scene.getParScenId())) { // 父子关系
	 * RelEntity parentRel = new RelEntity();
	 * parentRel.setPreId(scene.getParScenId());
	 * parentRel.setAfterId(scene.getScenId()); parentRel.setIsUpdw("Y");
	 * parentRel.setCompType(ResLibType.SCENE.toString());
	 * parentRel.setRelStorePath(scene.getScenStorPath().replaceAll(FileEndEnum.INFO
	 * .toString(), FileEndEnum.RELATIONSHIP.toString())); rels.add(parentRel); } if
	 * (!minIOUtils.bucketExists(BucketLibType.getByContainsValue(resType).toString(
	 * ))) {
	 * minIOUtils.createBucket(BucketLibType.getByContainsValue(resType).toString())
	 * ; } // 上传info文件内容
	 * minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
	 * minioStorPath, new
	 * ByteArrayInputStream(JSONUtil.toJsonStr(scene).getBytes())); // 上传iml文件内容
	 * minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
	 * minioStorPath.replace(FileEndEnum.INFO.toString(),
	 * FileEndEnum.RELATIONSHIP.toString()), new
	 * ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes())); // 上传src文件内容（源文件）
	 * minIOUtils.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
	 * minioStorPath.replace(FileEndEnum.INFO.toString(),
	 * FileEndEnum.SOURCE.toString()), new
	 * ByteArrayInputStream(conflict.getResContent().getBytes())); } catch
	 * (Exception e) { logger.error(e.getMessage(), e); throw new
	 * TransactionalException("场景入库发生异常：" + e.getMessage()); } }
	 * 
	 * private Conflict analysisSceneConflict(String relativePath, String info,
	 * String filePath) throws Exception { Conflict conflict = new Conflict();
	 * conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/")
	 * + 1)); conflict.setOrgFilepath(filePath);
	 * 
	 * // 获取上传的临时文件中的对应内容并转化为scene对象 SceneMetadata sceneMetaData =
	 * BeanUtil.mapToBean(JSON.parseObject(info), SceneMetadata.class, true,
	 * CopyOptions.create());
	 * conflict.setResContent(JSONUtil.toJsonStr(sceneMetaData));
	 * conflict.setResIml(JSONUtil.toJsonStr(sceneMetaData.getReference())); Scene
	 * scene = ConvertUtil.describeToScene(sceneMetaData); // 冲突ID
	 * conflict.setId(UUID.randomUUID().toString()); String minioStorPath =
	 * scene.getScenStorPath(); conflict.setResFilepath(minioStorPath); //
	 * 判断场景的存储对象是否存在 if
	 * (minIOUtils.isObjectExist(BucketLibType.SCENE_BUCKET.toString(),
	 * minioStorPath)) { // 获取库中已存在的场景的内容进行比对 InputStream is =
	 * minIOUtils.getObject(BucketLibType.SCENE_BUCKET.toString(), minioStorPath);
	 * String content = IoUtil.read(is, Charset.forName("UTF-8")); boolean isEq =
	 * true; // 如果获取的文件内容不为空 if (StringUtils.isNotEmpty(content)) { Scene
	 * sceneTarget = BeanUtil.mapToBean( (StringUtils.isEmpty(content) ?
	 * JSONUtil.createObj() : JSONUtil.parseObj(content)), Scene.class, true,
	 * CopyOptions.create()); isEq = scene.equals(sceneTarget); } else { isEq =
	 * false; } conflict.setConfType( !isEq ?
	 * ConflictType.VERSION_INCONSISTENCY.toString() :
	 * ConflictType.NORMAL.toString()); conflict.setConfCause( !isEq ?
	 * ConflictType.VERSION_INCONSISTENCY_TEXT.toString() :
	 * ConflictType.NORMAL_TEXT.toString()); } else {
	 * conflict.setConfType(ConflictType.NOT_FOUND.toString());
	 * conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString()); }
	 * conflict.setResType(ResLibType.SCENE.toString());
	 * conflict.setConfVersion(scene.getVersion()); conflict.setCreatedBy("system");
	 * conflict.setCreationDate(new
	 * SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
	 * conflict.setCreationIp(Ipv4Util.LOCAL_IP);
	 * conflict.setResId(scene.getScenId()); return conflict; }
	 */

}
