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
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.CompPagelogic;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.PageFlowCompMetadata;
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
@Service(BaseSourceConstants.PAGE_LOGIC_COMP)
public class PageLogicCompStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public PageLogicCompStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}


	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)  throws Exception {
		
		return CollUtil.toList(analysisLogicCompConflict(relativePath, info, replace, filePath));
	}

	private Conflict analysisLogicCompConflict(String relativePath, String info, String iml, String filePath)
			throws Exception {
		Conflict conflict = new Conflict();
		conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
		conflict.setOrgFilepath(filePath);
		conflict.setResIml(iml);
		conflict.setResContent(info);
		PageFlowCompMetadata pageFlowCompMetadata = BeanUtil.mapToBean(JSON.parseObject(info),
				PageFlowCompMetadata.class, true, CopyOptions.create());
		CompPagelogic compPagelogic = describeToCompPageLogic(pageFlowCompMetadata);
		conflict.setId(UUID.randomUUID().toString());
		String minioStorPath = compPagelogic.getPagelogicPath();
		conflict.setResFilepath(minioStorPath);
		// 判断存储的对象是否存在
		if (minIOUtils.isObjectExist(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath)) {
			// 获取场景单元的内容比对
			InputStream is = minIOUtils.getObject(BucketLibType.PAGELOGICCOMP_BUCKET.toString(), minioStorPath);
			String content = IoUtil.read(is, Charset.forName("UTF-8"));
			boolean isEq = true;
			// 如果获取的文件内容不为空
			if (StringUtils.isNotEmpty(content)) {
				CompPagelogic compPagelogicTarget = BeanUtil.mapToBean(
						(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
						CompPagelogic.class, true, CopyOptions.create());
				isEq = compPagelogic.equals(compPagelogicTarget);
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
		conflict.setConfVersion(compPagelogic.getPagelogicVersion() + "");
		conflict.setCreatedBy("system");
		conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
		conflict.setCreationIp(Ipv4Util.LOCAL_IP);
		conflict.setResType(ResLibType.PAGE_LOGIC_COMP.toString());
		conflict.setResId(compPagelogic.getPagelogicCode());
		return conflict;
	}
	
	private CompPagelogic describeToCompPageLogic(PageFlowCompMetadata compMetadata) {
		CompPagelogic compPagelogic = new CompPagelogic();
		compPagelogic.setParentId(compMetadata.getReference().getBelong());
		compPagelogic.setPagelogicName(compMetadata.getMeta().getName());
		compPagelogic.setPagelogicCode(compMetadata.getMeta().getCode());
		compPagelogic.setPagelogicDesc(compMetadata.getMeta().getDescribe());
		compPagelogic.setPagelogicVersion(Double.parseDouble(
				StringUtils.isNotEmpty(compMetadata.getMeta().getVersion()) ? compMetadata.getMeta().getVersion()
						: "1.00"));
		compPagelogic.setPagelogicId(compMetadata.getMeta().getCode() + "_" + compPagelogic.getPagelogicVersion());
		compPagelogic.setPagelogicPath(compMetadata.getMeta().getCode() + "/" + compMetadata.getMeta().getCode()
				+ FileSuffixEnum.COMPONENT_PAGELOGIC + FileEndEnum.INFO);
		compPagelogic.setPagelogicInfo(JSONUtil.toJsonStr(compMetadata));
		compPagelogic.setCreatedBy(compMetadata.getMeta().getCreator());
		if (compMetadata.getMeta().getCreateTime() != 0) {
			compPagelogic.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(compMetadata.getMeta().getCreateTime())));
		}
		if (compMetadata.getMeta().getUpdateTime() != 0) {
			compPagelogic.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(compMetadata.getMeta().getUpdateTime())));
		}
		return compPagelogic;
	}

}
