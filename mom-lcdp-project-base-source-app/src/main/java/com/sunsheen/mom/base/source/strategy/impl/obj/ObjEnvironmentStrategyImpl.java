/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl.obj;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service("obj-environment")
public class ObjEnvironmentStrategyImpl implements ComponentStrategy {

	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)
			throws Exception {

		return Collections.emptyList();
	}

}
