package com.sunsheen.mom.task.service;

import com.sunsheen.mom.common.pojo.Restful;

import java.util.Map;


/**
 * @author xiangwei，zhengfan
 **/
public interface Userservice {
	/**
	 * 获取用户列表
	 * 
	 * @return
	 */
	default Restful getUserList(String projectId, String roleCode) {
		return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
	};

	/**
	 * 获取用户明细
	 * 
	 * @param userId
	 * @return
	 */
	Map<String, Object> getUserInfoById(String userId);

	/**
	 * 当前用户角色列表
	 * 
	 * @param userId
	 * @return
	 */
	default Restful getRoleList(String userId) {
		return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
	};
}
