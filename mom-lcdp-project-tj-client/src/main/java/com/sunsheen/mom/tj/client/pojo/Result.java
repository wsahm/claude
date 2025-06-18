/**
 * @projectName:hearken-das-app-demo
 * @date:2021年3月1日 下午9:10:30
 * @author:xiaohui
 * Copyright: 2021 www.sunsheen.cn Inc. All rights reserved.
 * 注意：本内容仅限于成都淞幸科技有限责任公司内部传阅，禁止外泄以及用于其他的商业目的
 */
package com.sunsheen.mom.tj.client.pojo;

/**
 * REST接口的响应数据结构
 * @author xiaohui
 */
public class Result<T> {
	/**
	 * 请求成功的代码
	 */
	public static final String CODE_OK="1";
	/**
	 * 请求失败的代码
	 */
	public static final String CODE_ERROR="0";
	/**
	 * 返回的msg
	 */
	public static final String SUCCESS_MSG="success";
	/**
	 * 请求代码的默认值
	 */
	private String code=CODE_OK;
	/**
	 * 返回信息的默认值
	 */
	private String msg=SUCCESS_MSG;
	/**
	 * 返回的数据
	 */
	private T data;

	/**
	 * 请求代码的get方法
	 * @return String
	 */
	public String getCode() {
		return code;
	}
	/**
	 * 请求代码的set方法
	 * @param code 请求代码
	 */
	public void setCode(String code) {
		this.code = code;
	}

	/**
	 * 返回信息的get方法
	 * @return String
	 */
	public String getMsg() {
		return msg;
	}

	/**
	 * 返回信息的set方法
	 * @param msg 返回信息
	 */
	public void setMsg(String msg) {
		this.msg = msg;
	}

	/**
	 * 返回数据的get方法
	 * @return Object
	 */
	public T getData() {
		return data;
	}

	/**
	 * 返回数据的set方法
	 * @param data 返回数据
	 */
	public void setData(T data) {
		this.data = data;
	}

	public boolean isSuccess() {
		return CODE_OK.equals(code);
	}

}
