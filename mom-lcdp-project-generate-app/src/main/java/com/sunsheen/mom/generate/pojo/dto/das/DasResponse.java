package com.sunsheen.mom.generate.pojo.dto.das;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DasResponse<T> {

    /**
     * 类型
     */
    private String type;

    private Boolean status;

    /**
     * 异常状态码.正常情况下没有值。
     */
    private Object code;

    /**
     * 描述
     */
    private String msg;

    /**
     * 如果是分页，保存数据大小
     */
    private Long count;

    /**
     * 返回的业务数据。
     */
    private T data;


}
