/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.SceneUnitMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.entity.SceneUnit;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.common.constants.PrefixConstants;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata;
import com.sunsheen.mom.common.pojo.metadata.SceneUnitMetadata.FlowChildren;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service(BaseSourceConstants.SCENE_UNIT)
public class SceneUnitStrategyImpl implements ComponentStrategy<SceneUnit> {

	@Autowired
	private SceneUnitMapper sceneUnitMapper;
	@Autowired
	private StorageService memoryService;

	@Override
	public void inputLib(Conflict conflict, String resType, String minioStorPath, List<SceneUnit> datas,
			Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
		inputSceneUnitLib(conflict, resType, minioStorPath, datas, versionMap, relsEntities);
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		return CollUtil.toList(analysisSceneUnitConflict(relativePath, info, filePath));
	}

	private void inputSceneUnitLib(Conflict conflict, String resType, String minioStorPath, List<SceneUnit> sceneunits,
			Map<String, String> versionMap,  List<RelEntity>... relsEntities) throws Exception {
		try {
			SceneUnitMetadata unitMetadata = JSONUtil.toBean(conflict.getResContent(), SceneUnitMetadata.class);
			SceneUnit sceneUnit = ConvertUtil.convertSceneUnitMetadataToSceneUnit(unitMetadata);
			String code = sceneUnit.getUnitCode();
			String originVersion = sceneUnit.getVersion();
			List<RelEntity> unitAndLibRels = relsEntities[0];
			switch (conflict.getHandleType()) {
			case HANDLE_TYPE_COVER: {
				versionMap.put(code, originVersion);
				// 修改数据库信息
				sceneUnitMapper.updateSceneUnitMaxVersion(sceneUnit);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				break;
			}
			case HANDLE_TYPE_CREATE: {
				String version = sceneUnitMapper.getMaxVersionByCode(code);
				if (CharSequenceUtil.isEmpty(version)) {
					versionMap.put(code, originVersion);
				} else {
					double actualVersion = Double.parseDouble(version) + BaseSourceConstants.ADD_VERSION;
					versionMap.put(code, actualVersion + "");
				}

				sceneunits.add(sceneUnit);
				break;
			}
			case HANDLE_TYPE_NORMAL: {
				String version = sceneUnitMapper.getMaxVersionByCode(code);
				if (CharSequenceUtil.isEmpty(version)) {
					versionMap.put(code, BaseSourceConstants.INIT_VERSION);
				} else {
					versionMap.put(code, originVersion);
				}
				break;
			}
			default:
				return;
			}

			String unitId = sceneUnit.getUnitId();
			List<RelEntity> rels = new ArrayList<>();
			RelEntity preRel = new RelEntity();
			if (sceneUnit.getPrimaryObj() != null && StrUtil.isNotEmpty(sceneUnit.getPrimaryObj().getPrimObjId())) {
				// 主对象
				preRel.setPreId(unitId);
				preRel.setAfterId(sceneUnit.getPrimaryObj().getPrimObjId());
				preRel.setIsUpdw("N");
				preRel.setCompType(ResLibType.OBEJCT_DATA.toString());
				preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(),
						FileEndEnum.RELATIONSHIP.toString()));
				preRel.setCreationDate(DateUtil.formatLocalDateTime(LocalDateTime.now()));
				unitAndLibRels.add(preRel);
				rels.add(preRel);
			}
			ObjectDataMetadata objectData = unitMetadata.getReference().getObjectData();
			getObjectDataRel(sceneUnit, objectData, unitAndLibRels, rels);
			// 平级置关系 页面
			if (sceneUnit.getPrimaryPageId() != null && StringUtils.isNotEmpty(sceneUnit.getPrimaryPageId())) {
				// 主页面
				preRel = new RelEntity();
				preRel.setPreId(sceneUnit.getUnitId());
				preRel.setAfterId(sceneUnit.getPrimaryPageId());
				preRel.setIsUpdw("N");
				preRel.setCompType(ResLibType.PAGE.toString());
				preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(),
						FileEndEnum.RELATIONSHIP.toString()));
				preRel.setCreationDate(DateUtil.formatLocalDateTime(LocalDateTime.now()));
				unitAndLibRels.add(preRel);
				rels.add(preRel);
			}
			// 关联的页面与页面逻辑流
			List<FlowChildren> childrens = unitMetadata.getSource().getFlow().getChildren();
			if (CollUtil.isNotEmpty(childrens)) {
				for (FlowChildren child : childrens) {
					if (child.getId().startsWith(PrefixConstants.PAGE_CODE_PREFIX_PG)) {
						preRel = new RelEntity();
						preRel.setPreId(sceneUnit.getUnitId());
						preRel.setAfterId(child.getId());
						preRel.setIsUpdw("N");
						preRel.setCompType(ResLibType.PAGE.toString());
						preRel.setRelStorePath(sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(),
								FileEndEnum.RELATIONSHIP.toString()));
						preRel.setCreationDate(DateUtil.formatLocalDateTime(LocalDateTime.now()));
						unitAndLibRels.add(preRel);
						rels.add(preRel);
					}
				}
			}

			// 上传info文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
					new ByteArrayInputStream(JSONUtil.toJsonStr(sceneUnit).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(JSONUtil.toJsonStr(rels).getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));
		} catch (Exception e) {
			e.printStackTrace();
			// transactionManager.rollback(transactionStatus);
			throw new TransactionalException("场景单元入库发生异常：" + e.getMessage());
		}
	}

	private void getObjectDataRel(SceneUnit sceneUnit, ObjectDataMetadata objectData, List<RelEntity> unitAndLibRels,
			List<RelEntity> rels) {
		if (objectData == null) {
			return;
		}
		String unitId = sceneUnit.getUnitId();
		// 平级置关系 数据对象
		List<String> objDatas = objectData.getData();
		String type = ResLibType.OBEJCT_DATA.toString();
		String path = sceneUnit.getUnitStorPath().replaceAll(FileEndEnum.INFO.toString(),
				FileEndEnum.RELATIONSHIP.toString());
		List<RelEntity> tmps = getRelEntities(objDatas, unitId, type, path);
		unitAndLibRels.addAll(tmps);
		rels.addAll(tmps);
		// 平级关系 角色
		List<String> roles = objectData.getRole();
		List<RelEntity> tmpRoless = getRelEntities(roles, unitId, ResLibType.OBJECT_ROLE.toString(), path);
		unitAndLibRels.addAll(tmpRoless);
		rels.addAll(tmpRoless);
		// 平级关系 内外部接口
		List<ObjectDataMetadata.Service> services = objectData.getService();
		if (CollUtil.isEmpty(services)) {
			return;
		}
		for (ObjectDataMetadata.Service service : services) {
			String code = service.getCode();
			String serviceType = service.getType();
			serviceType = "service_" + serviceType;
			RelEntity relEntity = new RelEntity();
			relEntity.setPreId(unitId);
			relEntity.setAfterId(code);
			relEntity.setIsUpdw("N");
			relEntity.setCompType(serviceType);
			relEntity.setRelStorePath(path);
			relEntity.setCreationDate(DateUtil.formatLocalDateTime(LocalDateTime.now()));
			unitAndLibRels.add(relEntity);
			rels.add(relEntity);
		}
	}

	private List<RelEntity> getRelEntities(List<String> datas, String unitId, String type, String path) {
		List<RelEntity> result = new ArrayList<>();
		if (CollUtil.isEmpty(datas)) {
			return result;
		}
		for (String data : datas) {
			RelEntity preRel = new RelEntity();
			preRel.setPreId(unitId);
			preRel.setAfterId(data);
			preRel.setIsUpdw("N");
			preRel.setCompType(type);
			preRel.setRelStorePath(path);
			preRel.setCreationDate(DateUtil.formatLocalDateTime(LocalDateTime.now()));
			result.add(preRel);
		}
		return result;
	}

	private Conflict analysisSceneUnitConflict(String relativePath, String info, String filePath) throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		SceneUnitMetadata sceneUnitMetadata = JSONUtil.toBean(info, SceneUnitMetadata.class);
		conflict.setResContent(info);
		conflict.setResIml(JSONUtil.toJsonStr(sceneUnitMetadata.getReference()));
		conflict.setId(UUID.randomUUID().toString());
		SceneUnit sceneUnit = ConvertUtil.convertSceneUnitMetadataToSceneUnit(sceneUnitMetadata);
		String minioStorPath = sceneUnit.getUnitStorPath();
		conflict.setResFilepath(minioStorPath);

		// 判断存储的对象是否存在
		if (memoryService.isObjectExist(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = memoryService.getObject(BucketLibType.SCENEUNIT_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, StandardCharsets.UTF_8);
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				SceneUnit sceneUnitTarget = BeanUtil.mapToBean(JSONUtil.parseObj(content), SceneUnit.class, true,
						CopyOptions.create());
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

}
