package com.sunsheen.mom.generate.strategy.impl.code;

import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 页面逻辑流的物质编码
 */
@Service(ProjectConstants.PAGE_FLOW)
public class PageFlowCodeStrategy implements MaterialCodeStrategy {

    private final static String ONE_CODE = Constants.PAGE_FLOW_CODE_PREFIX_PL;

    /**
     * @param params 获取页面逻辑流的物质编码不需要参数
     * @return
     */
    @Override
    public String getCode(String... params) {
        return ONE_CODE + "." + RandomUtil.randomString(ProjectConstants.CAPITAL_LETTER_26, 4);
    }
}
