/**
 *
 */
package com.sunsheen.mom.base.source.strategy;

import java.io.File;
import java.util.List;

import com.sunsheen.mom.base.source.pojo.entity.Conflict;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
public interface ComponentStrategy {
	default File downLoad(String id, String fileName) {
		return null;
	}
	
	List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath) throws Exception;
	
	default void inputLib() {}

}
