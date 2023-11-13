package com.sunsheen.mom.generate.strategy;

/**
 * 物质编码的策略模式
 */
public interface MaterialCodeStrategy {

    /**
     * 获取物质编码
     *
     * @param params 针对于不同的类型,需要传入的参数不同
     * @return
     */
    String getCode(String... params);

    /**
     * 更新物质编码
     *
     * @param oldCode 原始的物质编码
     * @param params
     * @return
     */
    default String update(String oldCode, String... params) {
        return oldCode;
    }

}
