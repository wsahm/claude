package com.sunsheen.mom.generate.strategy.impl;

import cn.hutool.core.util.RandomUtil;
import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import org.springframework.stereotype.Service;

/**
 * 页面逻辑流的物质编码
 */
@Service("page-flow")
public class PageFlowCodeStrategy implements MaterialCodeStrategy {

    private final static String ONE_CODE = "PL";
    private final static String BASESTRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * @param params 获取页面逻辑流的物质编码不需要参数
     * @return
     */
    @Override
    public String getCode(String... params) {
        return ONE_CODE + "." + RandomUtil.randomString(BASESTRING, 4);
    }
}
