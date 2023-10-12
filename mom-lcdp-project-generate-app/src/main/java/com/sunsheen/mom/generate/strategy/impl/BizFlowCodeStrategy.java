package com.sunsheen.mom.generate.strategy.impl;

import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 业务逻辑流的物质编码
 */
@Service("biz-flow")
public class BizFlowCodeStrategy implements MaterialCodeStrategy {


    private final static String ONE_CODE = "BL";
    private final static String BASESTRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    @Override
    public String getCode(String... params) {
        return ONE_CODE + "." + RandomUtil.randomString(BASESTRING, 4);
    }
}
