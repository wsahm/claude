package com.sunsheen.mom.tj.client.pojo;

import lombok.Data;

/**
 * 分页返回
 * @author ws
 */
@Data
public class PageResult<T> {
    private long total;
    private T data;
}
