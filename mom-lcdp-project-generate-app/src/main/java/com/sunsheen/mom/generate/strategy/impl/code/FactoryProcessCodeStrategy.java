/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.code;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;

import cn.hutool.core.util.RandomUtil;

/**
 * 
 * @author zhengfan
 * @date 2025年5月25日
 */
@Service(ProjectConstants.FACTORY_PROCESS)
public class FactoryProcessCodeStrategy implements MaterialCodeStrategy {

	private static final String ONE_CODE = Constants.PRO_FACTORY_PROCESS_CODE_PREFIX_PFR;

	@Override
	public String getCode(String... params) {
		return ONE_CODE + "." + RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
	}
}
