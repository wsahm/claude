package com.sunsheen.mom.common.pojo;

import com.sunsheen.mom.common.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type Restful
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restful<T> {

    public static final int CODE_OK = 0;
    public static final int CODE_ERROR = 1;

    /**
     * 状态 0-表示成功  1-表示失败
     */
    @Builder.Default
    private int code = CODE_OK;

    /**
     * 请求状态
     */
    @Builder.Default
    private int status = 200;

    /**
     * 返回信息
     */
    private String msg;

    /**
     * 数组总条数
     */
    private int count;

    /**
     * 数据
     */
    private T data;

    public boolean isSuccess() {
        return code == CODE_OK;
    }

    public static <T> Restful<T> ok(String message) {
        return ok(message, null);
    }

    public static <T> Restful<T> ok(String message, T data) {
        Restful<T> restful = new Restful<>();
        restful.setMsg(message);
        restful.setData(data);
        return restful;
    }

    public static <T> Restful<T> okWithData(T data) {
        return ok("操作成功", data);
    }
    
    public static <T> Restful<T> error(String msg) {
    	return error(msg, null);
    }
    
    public static <T> Restful<T> error(String msg, T data) {
        Restful<T> restful = new Restful<>();
        restful.setCode(CODE_ERROR);
        restful.setMsg(msg);
        restful.setData(data);
        return restful;
    }

    public static Restful<?> error(ErrorCode code) {
        return Restful.builder().code(code.getCode()).msg(code.getMessage()).data(null).build();
    }

}
