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
 * @author zhengfan
 * @date 2024年9月9日 服务装配组件的物资编码
 */
@Service(ProjectConstants.SERVICE_ASSEMBLE)
public class ServiceAssembleCodeStrategy implements MaterialCodeStrategy {

	private static final String ONE_CODE = Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA;

	@Override
	public String getCode(String... params) {
		return ONE_CODE + "." + RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
	}
}
