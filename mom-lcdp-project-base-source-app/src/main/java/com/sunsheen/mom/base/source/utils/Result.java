package com.sunsheen.mom.base.source.utils;

import cn.hutool.http.HttpStatus;
import lombok.Builder;
import lombok.Data;

/**
 * @author xiangwei
 */
@Builder
@Data
public class Result {
    private Integer code;
    private String msg;
    private Object data;

    public Result() {
    }

    public Result(Integer code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Result setOk(Object data) {
        this.code = HttpStatus.HTTP_OK;
        this.msg = "操作成功";
        this.data = data;
        return this;
    }

    public Result setErr(Object data) {
        this.code = HttpStatus.HTTP_INTERNAL_ERROR;
        this.msg = "操作失败，原因：" + data;
        return this;
    }

    public boolean isError() {
    	return HttpStatus.HTTP_INTERNAL_ERROR == code.intValue();
    }
    
    @Override
    public String toString() {
        return "{" +
                "code:" + code +
                ", msg:'" + msg + '\'' +
                ", data:" + data +
                '}';
    }
}
