package com.sunsheen.mom.base.source.ddd.page;

/**
 * 页面 Id
 *
 * @author wangning 2024/05/17
 */
public record PageId(String id) {
    public PageId(Long id) {
        this(String.valueOf(id));
    }
}
