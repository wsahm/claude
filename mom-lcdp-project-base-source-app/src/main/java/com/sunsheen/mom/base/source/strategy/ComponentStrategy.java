/**
 *
 */
package com.sunsheen.mom.base.source.strategy;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.tmp.MomBrTbTmp;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.io.FileUtil;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
public interface ComponentStrategy {
	static Logger logger = LoggerFactory.getLogger(ComponentStrategy.class);
	default File downLoad(String id, String fileName) {
		TmpMapper tmpMapper = SpringContextUtil.getBean(TmpMapper.class);
		MinIoClientConfig minIoClientConfig = SpringContextUtil.getBean(MinIoClientConfig.class);
		CommonParameterCfg parameterCfg = SpringContextUtil.getBean(CommonParameterCfg.class);
		try {
			MinIOUtils minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
					minIoClientConfig.getSecretKey());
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
			logger.error(e.getMessage(), e);
		}

		return null;
	}
	
	List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath) throws Exception;
	
	default void inputLib() {}

}
