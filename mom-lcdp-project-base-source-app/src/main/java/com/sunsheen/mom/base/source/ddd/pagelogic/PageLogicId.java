package com.sunsheen.mom.base.source.ddd.pagelogic;

/**
 * 页面逻辑流 Id
 *
 * @author wangning 2024/05/17
 */
public record PageLogicId(String id) {
    public PageLogicId(Long id) {
        this(String.valueOf(id));
    }
}
