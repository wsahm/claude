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
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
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

			File file = Paths.get(parameterCfg.getAnalysisTmpPath(), fileName + BaseSourceConstants.ZIP_SUFFIX)
					.toFile();

			FileUtil.writeFromStream(in, file);
			return file;
		} catch (Exception e) {
			// TODO: handle exception
		}

		return null;
	}
}
