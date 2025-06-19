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
 * 企业运营管控视图物质编码
 * @author ws
 * @date 2025年5月25日
 */
@Service(ProjectConstants.ENTERPRISE_VIEW)
public class EnterpriseViewCodeStrategy implements MaterialCodeStrategy {

	private static final String ONE_CODE = Constants.PRO_ENTERPRISE_VIEW_CODE_PREFIX_PFR;

	@Override
	public String getCode(String... params) {
		return ONE_CODE + "." + RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
	}
}
