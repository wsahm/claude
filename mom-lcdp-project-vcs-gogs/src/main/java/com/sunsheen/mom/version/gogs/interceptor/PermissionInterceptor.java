/**
 * 
 */
package com.sunsheen.mom.version.gogs.interceptor;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * @author zhengfan
 * @Date 2023年6月27日
 * @Type PermissionInterceptor
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor{
	/**
	 * 方法执行前
	 */
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		System.out.println("测试");
		String token = request.getHeader("Authorization");
		return true;
	}
	/**
	 * 方法执行后，afterCompletion在视图渲染后，前后端分离时将永不会执行
	 */
	@Override
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			ModelAndView modelAndView) throws Exception {
		HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
	}
}
