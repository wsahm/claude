/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 
 * @author ws
 */
@Service(ProjectConstants.FACTORY_MODEL)
public class FactoryModelCodeStrategy implements MaterialCodeStrategy {

	private static final String ONE_CODE = Constants.PRO_FACTORY_MODEL_CODE_PREFIX_PFR;

	@Override
	public String getCode(String... params) {
		return ONE_CODE + "." + RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
	}
}
