package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 业务逻辑流的物质编码
 */
@Service("biz-flow")
public class BizFlowCodeStrategy implements MaterialCodeStrategy {


    private final static String ONE_CODE = Constants.BIZ_FLOW_CODE_PREFIX_BL;

    @Override
    public String getCode(String... params) {
        return ONE_CODE + "." + RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
    }
}
