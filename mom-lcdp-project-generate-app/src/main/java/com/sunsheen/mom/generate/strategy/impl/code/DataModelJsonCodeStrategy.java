package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 页面的物质编码
 */
@Service(ProjectConstants.DATA_MODEL_JSON)
public class DataModelJsonCodeStrategy implements MaterialCodeStrategy {

	private final static String ONE_CODE = Constants.DATA_MODEL_JSON_PREFIX_DM;

	/**
	 * @param params 不需要参数
	 * @return
	 */
	@Override
	public String getCode(String... params) {
		return ONE_CODE + "." + RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
	}
}
