package com.sunsheen.mom.common.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiaohui
 *
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class JWTPayload {
	/**
	 * 主题
	 */
	private String sub = "";
	/**
	 * 签发人
	 */
	private String iss = "";
	/**
	 * 过期时间
	 */
	private Long exp;
	/**
	 * 签发时间
	 */
	private Long iat;
	/**
	 * 用户唯一标识
	 */
	private String id = "";
	/**
	 * 账号
	 */
	private String account = "";
	/**
	 * 用户名
	 */
	private String name = "";
	/**
	 * 认证源id
	 */
	private String sourceId;
	/**
	 * 用户类型
	 */
	private String type = "";
	/**
	 * 头像
	 */
	private String avatar = "";
	/**
	 * 个人介绍页地址。Profile page URL
	 */
	private String profile = "";
	/**
	 * 扩展字段
	 */
	private String ext = "";

	private List<String> roles;

	public JWTPayload setRoles(List<String> roles) {
		this.roles = roles;
		return this;
	}

	public JWTPayload setSub(String sub) {
		this.sub = sub;
		return this;
	}

	public JWTPayload setIss(String iss) {
		this.iss = iss;
		return this;
	}

	public JWTPayload setExp(Long exp) {
		this.exp = exp;
		return this;
	}

	public JWTPayload setIat(Long iat) {
		this.iat = iat;
		return this;
	}

	public JWTPayload setId(String id) {
		this.id = id;
		return this;
	}

	public JWTPayload setAccount(String account) {
		this.account = account;
		return this;
	}

	public JWTPayload setName(String name) {
		this.name = name;
		return this;
	}

	public JWTPayload setSourceId(String sourceId) {
		this.sourceId = sourceId;
		return this;
	}

	public JWTPayload setType(String type) {
		this.type = type;
		return this;
	}

	public JWTPayload setAvatar(String avatar) {
		this.avatar = avatar;
		return this;
	}

	public JWTPayload setProfile(String profile) {
		this.profile = profile;
		return this;
	}

	public JWTPayload setExt(String ext) {
		this.ext = ext;
		return this;
	}
}
