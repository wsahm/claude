/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.FuncServ;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.ConvertUtil;
import com.sunsheen.mom.base.source.utils.MinIOUtils;
import com.sunsheen.mom.common.pojo.metadata.object.ServiceMetadata;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.json.JSONUtil;
import io.micrometer.common.util.StringUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service(BaseSourceConstants.SERVICE)
public class ServiceStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public ServiceStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}


	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)  throws Exception {
		
		return analysisServiceConflict(relativePath, info, filePath);
	}
	
	private List<Conflict> analysisServiceConflict(String relativePath, String info, String filePath) throws Exception {
		List<Conflict> conflicts = new ArrayList<>();
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		ServiceMetadata serviceMetadata = JSONUtil.toBean(info, ServiceMetadata.class);
		conflict.setResIml(JSONUtil.toJsonStr(serviceMetadata.getReference()));
		conflict.setResContent(info);
		FuncServ funcServ = 
				ConvertUtil.convertServiceMetadataToService(serviceMetadata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = funcServ.getStorePath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				FuncServ servTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						FuncServ.class, true, CopyOptions.create());
				isEq = funcServ.equals(servTarget);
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
		conflict.setConfVersion(funcServ.getVersion() + "");
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.SERVICE.toString());
		conflict.setResId(funcServ.getId());
		conflicts.add(conflict);
		return conflicts;
	}

	/*
	private List<Conflict> analysisServiceConflictOld(String relativePath, String info, String filePath) throws Exception {
		List<Conflict> conflicts = new ArrayList<>();

		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		ServiceMetadata serviceMetadata = BeanUtil.mapToBean(JSON.parseObject(info), ServiceMetadata.class, true,
				CopyOptions.create());
		conflict.setResIml(JSONUtil.toJsonStr(serviceMetadata.getReference()));
		conflict.setResContent(info);
		FuncServ funcServ = 
				ConvertUtil.describeToService(serviceMetadata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = funcServ.getStorePath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.SERVICE_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				FuncServ servTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						FuncServ.class, true, CopyOptions.create());
				isEq = funcServ.equals(servTarget);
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
		conflict.setConfVersion(funcServ.getVersion() + "");
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.SERVICE.toString());
		conflict.setResId(funcServ.getId());
		conflicts.add(conflict);
		return conflicts;
	}*/
	

}
