package com.sunsheen.mom.base.source.utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.sunsheen.jfids.das.spring.registry.client.util.SpringContextUtil;
import com.sunsheen.mom.base.source.api.IamApi;
import com.sunsheen.mom.base.source.pojo.entity.User;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.text.CharSequenceUtil;
import jakarta.servlet.http.HttpServletRequest;

public class TokenUtil {
	private static final String TOKEN = "token";
	private static final String DAS_ACCESS_TOKEN = "das-access-token";
	private static final String DAS_ACCESS_REFRESH_TOKEN = "das-access-refresh-token";
	private static final String DEFAULT_USERID = "developer";

	public static String getTokenUserId() {
		try {
			// 取出token
			String token = getToken();
			if (CharSequenceUtil.isEmpty(token)) {
				return DEFAULT_USERID;
			}
			// 本地 token
			if (JWT.decode(token).getAudience() != null) {
				String userId = BeanUtil.mapToBean(JSON.parseObject(JWT.decode(token).getAudience().get(0)), User.class,
						true, CopyOptions.create()).getUserid();
				if (userId != null) {
					return userId;
				}
				return DEFAULT_USERID;
			}
			// IAM token
			IamApi iamApi = SpringContextUtil.getBean(IamApi.class);
			ResponseEntity<String> entity = iamApi.getPayload(token);
			if (HttpStatus.OK.value() != entity.getStatusCode().value()) {
				return DEFAULT_USERID;
			}
			JSONObject jsonObject = JSONObject.parseObject(entity.getBody());
			return jsonObject.getJSONObject("data").getString("id");
		} catch (Exception e) {
			// TODO
			e.printStackTrace();
			return DEFAULT_USERID;
		}

	}

	public static User getTokenUser() {
		try {
			// 取出token
			String token = getToken();
			if (CharSequenceUtil.isEmpty(token)) {
				return new User();
			}
			// 本地 token
			if (JWT.decode(token).getAudience() != null) {
				User user = BeanUtil.mapToBean(JSON.parseObject(JWT.decode(token).getAudience().get(0)), User.class,
						true, CopyOptions.create());
				return user;
			}
			// IAM token
			IamApi iamApi = SpringContextUtil.getBean(IamApi.class);
			ResponseEntity<String> entity = iamApi.getPayload(token);
			if (HttpStatus.OK.value() != entity.getStatusCode().value()) {
				return new User();
			}

			JSONObject jsonObject1 = JSONObject.parseObject(entity.getBody());
			JSONObject jsonObject = JSONObject.parseObject(jsonObject1.getString("data"));
			User user = new User();
			user.setUserid(jsonObject.getString("id"));
			user.setAccount(jsonObject.getString("account"));
			user.setUsername(jsonObject.getString("name"));

			return user;
		} catch (Exception e) {
			// TODO
			e.printStackTrace();
			return new User();
		}

	}

	public static HttpServletRequest getRequest() {
		ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
				.getRequestAttributes();

		return requestAttributes == null ? null : requestAttributes.getRequest();
	}

	private static String getToken() {
		HttpServletRequest request = getRequest();
		if (request == null) {
			return "";
		}
		String token = request.getHeader(TOKEN);
		if (CharSequenceUtil.isNotEmpty(token)) {
			return token;
		}
		token = request.getHeader(DAS_ACCESS_TOKEN);
		if (CharSequenceUtil.isNotEmpty(token)) {
			return token;
		}
		token = request.getHeader(DAS_ACCESS_REFRESH_TOKEN);
		if (CharSequenceUtil.isNotEmpty(token)) {
			return token;
		}
		return "";
	}
}
