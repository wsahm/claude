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
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.enums.BucketLibType;
import com.sunsheen.mom.base.source.pojo.enums.ConflictType;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;
import com.sunsheen.mom.base.source.pojo.metadata.BaseMetadata;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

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
@Service("domain")
public class DomainStrategyImpl implements ComponentStrategy{
	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private TmpMapper tmpMapper;

	public DomainStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {
		return analysisDomainConflict(relativePath, info, filePath);
	}
	
	private List<Conflict> analysisDomainConflict(String relativePath, String info, String filePath) throws Exception {

		List<Conflict> retConflicts = new ArrayList<>();
		if (StringUtils.isNotEmpty(info)) {
			Map<String, Object> domainJson = JSONUtil.toBean(info, Map.class);
			// Map domainJson = JSON.parseObject(info);
			// 遍历domain.domn.info文件中的key
			for (Map.Entry<String, Object> entry : domainJson.entrySet()) {
				Object value = entry.getValue();
				// 获取BaseMetaData对象
				BaseMetadata domainMetadata = BeanUtil.mapToBean(JSON.parseObject(value.toString()), BaseMetadata.class,
						true, CopyOptions.create());
				// 得到对象的描写信息和引用信息
				String tempInfo = domainMetadata.getMeta() != null ? domainMetadata.getMeta().toString() : "";
				String tempIml = domainMetadata.getReference() != null
						? JSONUtil.toJsonStr(domainMetadata.getReference())
						: "";

				Conflict conflict = new Conflict();
				conflict.setResFilepath(relativePath);
				conflict.setResFilename(relativePath.substring(relativePath.lastIndexOf("/") + 1));
				conflict.setOrgFilepath(filePath);
				conflict.setResContent(JSONUtil.toJsonStr(domainMetadata));
				conflict.setResIml(tempIml);
				Domain domain = describeToDomain(domainMetadata);
				// 冲突ID
				conflict.setId(UUID.randomUUID().toString());
				String minioStorPath = domain.getDomnStorPath();
				conflict.setResFilepath(minioStorPath);
				// 判断值设置冲突类型，判断是域
//        if (null == domain.getParDomnId() || "".equals(domain.getParDomnId())) {
				// 如果域已经存在
				if (minIOUtils.isFolderExist(BucketLibType.DOMAIN_BUCKET.toString(), domain.getDomnCode())) {
					// 获取域的内容比对
					InputStream is = minIOUtils.getObject(BucketLibType.DOMAIN_BUCKET.toString(), minioStorPath);
					String content = IoUtil.read(is, Charset.forName("UTF-8"));
					boolean isEq = true;
					// 如果获取的文件内容不为空
					if (StringUtils.isNotEmpty(content)) {
						Domain domainTarget = BeanUtil.mapToBean(
								(StringUtils.isEmpty(content) ? JSONUtil.createObj() : JSONUtil.parseObj(content)),
								Domain.class, true, CopyOptions.create());
						isEq = domain.equals(domainTarget);
					} else {
						isEq = false;
					}
					conflict.setConfType(
							!isEq ? ConflictType.VERSION_INCONSISTENCY.toString() : ConflictType.NORMAL.toString());
					conflict.setConfCause(!isEq ? ConflictType.VERSION_INCONSISTENCY_TEXT.toString()
							: ConflictType.NORMAL_TEXT.toString());
				} else {
					conflict.setConfType(ConflictType.NOT_FOUND.toString());
					conflict.setConfCause(ConflictType.NOT_FOUND_TEXT.toString());
				}
				conflict.setResType(ResLibType.DOAMIN.toString());
//        }
				conflict.setConfVersion(domain.getVersion());
				conflict.setCreatedBy("system");
				conflict.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
				conflict.setCreationIp(Ipv4Util.LOCAL_IP);
				conflict.setResId(domain.getDomnId());
				retConflicts.add(conflict);
			}
		}
		return retConflicts;
	}
	
	private Domain describeToDomain(BaseMetadata baseMetadata) {
		Domain domain = new Domain();
		domain.setDomnName(baseMetadata.getMeta().getName());
		domain.setDomnCode(baseMetadata.getMeta().getCode());
		domain.setDomnDesc(baseMetadata.getMeta().getDescribe());
		domain.setVersion(
				StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion()
						: "1.00");
		domain.setDomnId(baseMetadata.getMeta().getCode() + "_" + domain.getVersion());
		domain.setDomnStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode()
				+ FileSuffixEnum.DOMAIN + FileEndEnum.INFO);
		domain.setDomnTypeCode("prof_custom");
		domain.setDomnCplx("专业");
		domain.setDomnStyp("自定义");
		domain.setParDomnId(baseMetadata.getReference().getBelong());
		domain.setCreatedBy(baseMetadata.getMeta().getCreator());
		if (baseMetadata.getMeta().getCreateTime() != 0) {
			domain.setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(baseMetadata.getMeta().getCreateTime())));
		}
		if (baseMetadata.getMeta().getUpdateTime() != 0) {
			domain.setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
					.format(new Date(baseMetadata.getMeta().getUpdateTime())));
		}
		return domain;
	}
}
