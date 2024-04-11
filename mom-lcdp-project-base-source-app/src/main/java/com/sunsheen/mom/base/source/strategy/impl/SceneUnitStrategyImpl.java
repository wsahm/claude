/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.PrimaryObj;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.SceneUnitMetadata;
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
 * @date 2024年4月11日
 */
@Service("sceneunit")
public class SceneUnitStrategyImpl implements ComponentStrategy{
	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private TmpMapper tmpMapper;

	public SceneUnitStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		return CollUtil.toList(analysisSceneUnitConflict(relativePath, info, filePath));
	}
	
	private Conflict analysisSceneUnitConflict(String relativePath, String info, String filePath) throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		SceneUnitMetadata sceneUnitMetadata = BeanUtil.mapToBean(JSON.parseObject(info), SceneUnitMetadata.class, true,
				CopyOptions.create());
		conflict.setResIml(JSONUtil.toJsonStr(sceneUnitMetadata.getReference()));
		conflict.setResContent(JSONUtil.toJsonStr(sceneUnitMetadata));
		SceneUnit sceneUnit = describeToSceneUnit(sceneUnitMetadata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = sceneUnit.getUnitStorPath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				SceneUnit sceneUnitTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						SceneUnit.class, true, CopyOptions.create());
				isEq = sceneUnit.equals(sceneUnitTarget);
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
		conflict.setConfVersion(sceneUnit.getVersion());
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.SCENE_UNIT.toString());
		conflict.setResId(sceneUnit.getUnitCode());

		return conflict;
	}
	
	private SceneUnit describeToSceneUnit(SceneUnitMetadata metadata) {
		SceneUnit unit = new SceneUnit();
		unit.setUnitName(metadata.getMeta().getName());
		unit.setUnitCode(metadata.getMeta().getCode());
		unit.setUnitDesc(metadata.getMeta().getDescribe());
		unit.setVersion(
				StringUtils.isNotEmpty(metadata.getMeta().getVersion()) ? metadata.getMeta().getVersion() : "1.00");
		unit.setUnitId(metadata.getMeta().getCode() + "_" + unit.getVersion());
		unit.setUnitStorPath(metadata.getMeta().getCode() + "/" + metadata.getMeta().getCode()
				+ FileSuffixEnum.SCENE_UNIT + FileEndEnum.INFO);
		unit.setScenId(metadata.getReference().getBelong());
		unit.setPrimaryPageId(metadata.getReference().getPrimaryPage());
		PrimaryObj primaryObj = new PrimaryObj();
		primaryObj.setPrimObjId(metadata.getReference().getMainBizObject());
		unit.setPrimaryObj(primaryObj);
//        unit.set(metadata.getReference().getPrimaryObj());
		unit.setCreatedBy(metadata.getMeta().getCreator());
		if (metadata.getMeta().getCreateTime() != 0) {
			unit.setCreationDate(
					new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getCreateTime())));
		}
		if (metadata.getMeta().getUpdateTime() != 0) {
			unit.setLastEditDate(
					new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(metadata.getMeta().getUpdateTime())));
		}
		return unit;
	}


}
