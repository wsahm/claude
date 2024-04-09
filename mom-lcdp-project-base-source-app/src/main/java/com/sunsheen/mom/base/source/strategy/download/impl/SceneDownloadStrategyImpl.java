/**
 *
 */
package com.sunsheen.mom.base.source.strategy.download.impl;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.constants.Constants;
import com.sunsheen.mom.base.source.dao.DomainMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Domain;
import com.sunsheen.mom.base.source.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.base.source.pojo.tmp.MomBrTbTmp;
import com.sunsheen.mom.base.source.service.DownLoadService;
import com.sunsheen.mom.base.source.strategy.download.DownloadStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
@Service("scene")
public class SceneDownloadStrategyImpl implements DownloadStrategy {
	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private DownLoadService downLoadService;

	@Autowired
	private DomainMapper domainMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public SceneDownloadStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}

	@Override
	public File downLoad(String id, String fileName) {
		try {
			fileName = fileName.substring(0, fileName.indexOf("/"));
			MomBrTbTmp momBrTbTmp = tmpMapper.selecTbTmpById(id);
			String path = momBrTbTmp.getPath();
			int index = path.indexOf("/");
			String bucketName = path.substring(0, index);
			InputStream in = minIOUtils.getObject(bucketName, path.substring(index + 1));

			File file = Paths.get(parameterCfg.getAnalysisTmpPath(), fileName + Constants.ZIP_SUFFIX)
					.toFile();

			FileUtil.writeFromStream(in, file);
			return file;
		} catch (Exception e) {
			// TODO: handle exception
		}

		return null;
	}

	/**
	 * @param belong
	 * @return
	 */
	private Map<String, DomainMetadata> findDomainMetadataById(String belong) {
		if (CharSequenceUtil.isEmpty(belong)) {
			return new HashMap<>();
		}
		Map<String, DomainMetadata> result = new HashMap<>();
		Domain domain = domainMapper.getDomainInfoById(belong);
		if (domain == null || CharSequenceUtil.isEmpty(domain.getDomnId())) {
			return result;
		}
		DomainMetadata domainMetadata = convertDomainToMetadata(domain);
		result.put(domain.getDomnCode(), domainMetadata);
		result.putAll(findDomainMetadataById(domain.getParDomnId()));
		return result;
	}

	/**
	 * @param domain
	 * @return
	 */
	private DomainMetadata convertDomainToMetadata(Domain domain) {
		DomainMetadata domainMetadata = new DomainMetadata();
		DomainMetadata.Meta meta = new DomainMetadata.Meta();
		DomainMetadata.Reference reference = new DomainMetadata.Reference();
		// DomainMetadata.Source source = new DomainMetadata.Source();
		Domain parentDomain = domainMapper.getDomainInfoById(domain.getParDomnId());

		meta.setCode(domain.getDomnCode());
		meta.setName(domain.getDomnName());
		meta.setVersion(domain.getVersion());
		meta.setDescribe(domain.getDomnDesc());
		if (parentDomain != null && CharSequenceUtil.isNotEmpty(parentDomain.getDomnCode())) {
			reference.setBelong(parentDomain.getDomnCode());
		}

		domainMetadata.setMeta(meta);
		domainMetadata.setReference(reference);
		return domainMetadata;
	}

}
