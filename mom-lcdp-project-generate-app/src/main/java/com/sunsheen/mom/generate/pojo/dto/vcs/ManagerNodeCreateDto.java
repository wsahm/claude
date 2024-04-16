/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.vcs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2023年10月31日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManagerNodeCreateDto {
	/**
	 * 主机
	 */
	private String host;
	/**
	 * ip
	 */
	private int port;
	/**
	 * 用户名
	 */
	private String userName;
	/**
	 * 密码
	 */
	private String password;
	
	private String appRepo;
	
	private String jdkLocation;
}
