package com.sunsheen.mom.base.source.pojo;

import cn.hutool.http.HttpStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiangwei
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {
	@Builder.Default
	private Integer code = HttpStatus.HTTP_OK;
	private String msg;
	private Object data;
	private long total;

	public Result(Integer code, String msg, Object data) {
		this.code = code;
		this.msg = msg;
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

}
