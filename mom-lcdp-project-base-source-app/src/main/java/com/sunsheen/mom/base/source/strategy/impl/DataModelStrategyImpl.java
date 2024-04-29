/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.DataModelMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.DataModelMain;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.ImlFileMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.InfoFileMetadata;
import com.sunsheen.mom.base.source.service.StorageService;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;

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
@Service(BaseSourceConstants.DATA_MODEL)
public class DataModelStrategyImpl implements ComponentStrategy<DataModelMain> {

	@Autowired
	private DataModelMapper dataModelMapper;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;
	
	@Autowired
	private StorageService memoryService;

	@Override
	public void inputLib(Conflict conflict, String resType, String minioStorPath, List<DataModelMain> datas,
			Map<String, String> versionMap, String compImg, List<RelEntity>... relsEntities) throws Exception {
		inputDataModelLib(conflict, resType, minioStorPath, datas);
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {

		return CollUtil.toList(analysisDataModelConflict(relativePath, info, replace, filePath));
	}

	private void inputDataModelLib(Conflict conflict, String resType, String minioStorPath,
			List<DataModelMain> dataModels) throws Exception {
		try {
			// 根据文件内容获取Info中的Describe信息
			InfoFileMetadata.Describe infoDescribe = BeanUtil.mapToBean(JSONUtil.parseObj(conflict.getResContent()),
					InfoFileMetadata.class, true, CopyOptions.create()).getDescribe();
			// 根据文件内容获取Iml中的Describe信息
			ImlFileMetadata.Describe imlDescribe = BeanUtil.mapToBean(JSONUtil.parseObj(conflict.getResIml()),
					ImlFileMetadata.class, true, CopyOptions.create()).getDescribe();
			DataModelMain dataModel = ConvertUtil.describeToDataModel(infoDescribe, imlDescribe);
			// 覆盖
			if (conflict.getHandleType().equals(HANDLE_TYPE_COVER)) {
				// 修改数据库信息
				dataModelMapper.updateDataModelMaxVersion(dataModel);
				// 删除原来的对象
				memoryService.removeFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath);
				// 创建新版本
			} else if (conflict.getHandleType().equals(HANDLE_TYPE_CREATE)) {
				dataModels.add(dataModel);
			}
			// 上传info文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(), minioStorPath,
					new ByteArrayInputStream(JSONUtil.toJsonStr(dataModel).getBytes()));
			// 上传iml文件内容
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.RELATIONSHIP.toString()),
					new ByteArrayInputStream(conflict.getResIml().getBytes()));
			// 上传src文件内容（源文件）
			memoryService.uploadFile(BucketLibType.getByContainsValue(resType).toString(),
					minioStorPath.replace(FileEndEnum.INFO.toString(), FileEndEnum.SOURCE.toString()),
					new ByteArrayInputStream(conflict.getResContent().getBytes()));
		} catch (Exception e) {
			throw new TransactionalException("数据模型入库异常：" + e.getMessage());
		}
	}

	private Conflict analysisDataModelConflict(String relativePath, String info, String iml, String filePath)
			throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		conflict.setResIml(iml);
		conflict.setResContent(info);
		InfoFileMetadata infoFileMetadata = BeanUtil.mapToBean(
				(StringUtils.isEmpty(info) ? JSONUtil.createObj() : JSONUtil.parseObj(info)), InfoFileMetadata.class,
				true, CopyOptions.create());
		ImlFileMetadata imlFileMetadata = BeanUtil.mapToBean(
				(StringUtils.isEmpty(iml) ? JSONUtil.createObj() : JSONUtil.parseObj(iml)), ImlFileMetadata.class, true,
				CopyOptions.create());
		DataModelMain dataModelMain = ConvertUtil.describeToDataModel(infoFileMetadata.getDescribe(),
				imlFileMetadata.getDescribe());
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = dataModelMain.getDtmdStorPath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (memoryService.isObjectExist(BucketLibType.DATA_MODEL.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = memoryService.getObject(BucketLibType.DATA_MODEL.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				DataModelMain dataModelTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						DataModelMain.class, true, CopyOptions.create());
				isEq = dataModelMain.equals(dataModelTarget);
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
		conflict.setConfVersion(dataModelMain.getVersion());
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.DATA_MODEL.toString());
		conflict.setResId(dataModelMain.getDtmdCode());
		return conflict;
	}

}
