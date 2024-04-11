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

import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.DataModelMain;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.ImlFileMetadata;
import com.sunsheen.mom.base.source.pojo.metadata.InfoFileMetadata;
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
@Service("datamodel")
public class DataModelStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public DataModelStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}


	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)  throws Exception {
		
		return CollUtil.toList(analysisDataModelConflict(relativePath, info, replace, filePath));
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
		DataModelMain dataModelMain = describeToDataModel(infoFileMetadata.getDescribe(),
				imlFileMetadata.getDescribe());
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = dataModelMain.getDtmdStorPath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.DATA_MODEL.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.DATA_MODEL.toString(), minioStorPath);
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
	
	private DataModelMain describeToDataModel(InfoFileMetadata.Describe infoDescribe,
			ImlFileMetadata.Describe imlDescribe) {
		DataModelMain dataModelMain = new DataModelMain();

		dataModelMain.setDtmdName(infoDescribe.getAsName());
		dataModelMain.setDtmdCode(infoDescribe.getName());
		dataModelMain.setDtmdDesc(infoDescribe.getDesc());
		dataModelMain
				.setVersion(StringUtils.isNotEmpty(infoDescribe.getVersion()) ? infoDescribe.getVersion() : "1.00");
		dataModelMain.setDtmdId(dataModelMain.getDtmdId());
		dataModelMain.setDtmdStorPath(
				infoDescribe.getName() + "/" + infoDescribe.getName() + FileSuffixEnum.DATA_MODEL + FileEndEnum.INFO);
		// 设置数据模型是属于什么类型hkdas还是其他
		dataModelMain.setDtmdType("hkdas");
		dataModelMain.setDtmdRet(infoDescribe.getInfo());
		dataModelMain.setCreatedBy(infoDescribe.getCreateUserId());
		if (infoDescribe.getCreateTime() != 0) {
			dataModelMain.setCreationDate(
					new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(infoDescribe.getCreateTime())));
		}
		if (infoDescribe.getUpdateTime() != 0) {
			dataModelMain.setLastEditDate(
					new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(infoDescribe.getUpdateTime())));
		}
		return dataModelMain;
	}

}
