/**
 *
 */
package com.sunsheen.mom.base.source.strategy.impl;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.base.source.config.CommonParameterCfg;
import com.sunsheen.mom.base.source.config.MinIoClientConfig;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.dao.CompMapper;
import com.sunsheen.mom.base.source.dao.tmp.TmpMapper;
import com.sunsheen.mom.base.source.pojo.entity.Conflict;
import com.sunsheen.mom.base.source.strategy.ComponentStrategy;
import com.sunsheen.mom.base.source.utils.MinIOUtils;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
@Service(BaseSourceConstants.BUSINESS_LOGIC)
public class BusinessLogicCompStrategyImpl implements ComponentStrategy {

	private final MinIOUtils minIOUtils;
	@Autowired
	private CommonParameterCfg parameterCfg;

	@Autowired
	private CompMapper compMapper;

	@Autowired
	private TmpMapper tmpMapper;

	public BusinessLogicCompStrategyImpl(MinIoClientConfig minIoClientConfig) {
		minIOUtils = MinIOUtils.getMinIoUtils(minIoClientConfig.getEndpoint(), minIoClientConfig.getAccessKey(),
				minIoClientConfig.getSecretKey());
	}


	@Override
	public List<Conflict> analysisConflict(String relativePath, String info, String replace, String filePath)  throws Exception {
		
		return Collections.emptyList();
	}

}
