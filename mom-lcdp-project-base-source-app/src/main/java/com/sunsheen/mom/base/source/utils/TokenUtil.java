package com.sunsheen.mom.base.source.utils;

import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.sunsheen.mom.base.source.api.IamApi;
import com.sunsheen.mom.base.source.pojo.entity.User;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.text.CharSequenceUtil;
import jakarta.servlet.http.HttpServletRequest;

public class TokenUtil {
	public static String getTokenUserId() {
		// 取出token
		String token = getRequest().getHeader("token");
		if (CharSequenceUtil.isEmpty(token)) {
			return "";
		}
		// 本地 token
		if (JWT.decode(token).getAudience() != null) {
			System.out.println(JWT.decode(token).getAudience().get(0));
			String userId = BeanUtil.mapToBean(JSON.parseObject(JWT.decode(token).getAudience().get(0)), User.class,
					true, CopyOptions.create()).getUserid();
			if (userId != null) {
				return userId;
			}
			return "";
		}
		// IAM token
		IamApi iamApi = SpringContextHolder.getBean(IamApi.class);
		ResponseEntity<String> entity = iamApi.getPayload(token);
		if (HttpStatus.SC_OK != entity.getStatusCode().value()) {
			return "";
		}
		JSONObject jsonObject = JSONObject.parseObject(entity.getBody());
		return jsonObject.getString("id");
	}

	public static User getTokenUser() {
		// 取出token
		String token = getRequest().getHeader("token");
		if (CharSequenceUtil.isEmpty(token)) {
			return new User();
		}
		// 本地 token
		if (JWT.decode(token).getAudience() != null) {
			User user = BeanUtil.mapToBean(JSON.parseObject(JWT.decode(token).getAudience().get(0)), User.class, true,
					CopyOptions.create());
			return user;
		}
		// IAM token
		IamApi iamApi = SpringContextHolder.getBean(IamApi.class);
		ResponseEntity<String> entity = iamApi.getPayload(token);
		if (HttpStatus.SC_OK != entity.getStatusCode().value()) {
			return new User();
		}
		JSONObject jsonObject = JSONObject.parseObject(entity.getBody());
		User user = new User();
		user.setUserid(jsonObject.getString("id"));
		user.setAccount(jsonObject.getString("account"));
		user.setUsername(jsonObject.getString("name"));

		return user;
	}

	public static HttpServletRequest getRequest() {
		ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
				.getRequestAttributes();

		return requestAttributes == null ? null : requestAttributes.getRequest();
	}
}
