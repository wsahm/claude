/**
 *
 */
package com.sunsheen.mom.base.source.strategy;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionStatus;

import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.pojo.entity.RelEntity;
import com.sunsheen.mom.base.source.pojo.tmp.MomBrTbTmp;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

import cn.hutool.core.io.FileUtil;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
public interface ComponentStrategy<T> {
	static String ZIP_SUFFIX = ".hpk";
	String HANDLE_TYPE_COVER = "cover";
	String HANDLE_TYPE_CREATE = "create";
	String HANDLE_TYPE_NORMAL = "normal";
	static String NPM_CODE_SUFFIX = ".npmcode.zip";
	static Logger logger = LoggerFactory.getLogger(ComponentStrategy.class);

	default File downLoad(String id, String fileName) {
		TmpMapper tmpMapper = SpringContextUtil.getBean(TmpMapper.class);
		MinIoClientConfig minIoClientConfig = SpringContextUtil.getBean(MinIoClientConfig.class);
		CommonParameterCfg parameterCfg = SpringContextUtil.getBean(CommonParameterCfg.class);
		try {
			MinIOUtils minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(),
					minIoClientConfig.getAccessKey(), minIoClientConfig.getSecretKey());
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

	default void inputLib(Conflict conflict, String resType, String minioStorPath, List<T> datas,
			Map<String, String> versionMap, DataSourceTransactionManager transactionManager,
			TransactionStatus transactionStatus, String compImg, List<RelEntity>... relsEntities) throws Exception{
	}

}
