/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.vcs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

;

/**
 * @author zhengfan
 * @date 2024年9月19日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppDeployPackageDto {

	private String id;

	/**
	 * 
	 */
	private Integer status;
	
	private String projectName;

	/**
	 * 版本号
	 */
	private String version;

	private String details;

	private String creator;

	private String fileName;

	private Integer size;

	private Long updateTime;

	private Long createTime;

}
