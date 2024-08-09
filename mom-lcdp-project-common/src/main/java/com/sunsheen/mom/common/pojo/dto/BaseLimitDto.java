package com.sunsheen.mom.common.pojo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BaseLimitDto {

    /**
     * 排序字段
     */
    private String order;

    /**
     * 正序还是倒序{"asc", "desc"}
     */
    private String sort;

    /**
     * 当前页
     */
    private Integer page;

    /**
     * 页大小
     */
    private Integer limit;

    /**
     * 名字
     */
    private String name;
}
