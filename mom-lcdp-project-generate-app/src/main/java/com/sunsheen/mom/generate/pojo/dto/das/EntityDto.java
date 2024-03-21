package com.sunsheen.mom.generate.pojo.dto.das;


import lombok.Data;

/**
 * 返回的数据结构
 *
 * @author xiaohui
 */
@Data
public class EntityDto implements java.io.Serializable {
    private static final long serialVersionUID = 4329048184249741909L;

    /**
     * 类型
     */
    private String type;

    /**
     * 1-正常;0-发生异常。
     */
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
    private Object data;

}
