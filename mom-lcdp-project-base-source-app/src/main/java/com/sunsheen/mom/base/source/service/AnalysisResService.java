/**
 *
 */
package com.sunsheen.mom.base.source.service;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.base.source.exception.TransactionalException;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;

/**
 * @author zhengfan
 * @date 2024年4月28日
 */
public interface AnalysisResService {
	Map<String, Object> decompressZipRes(String bucketName, String filePath, String targetFold)
			throws Exception;
	
	List<Conflict> analysisConflict(Map<String, Object> fileMap, String filePath, String targetPath)
			throws Exception;
	
	void inputLibByTempFileId(List<Conflict> conflicts, String templibId) throws TransactionalException;

}
