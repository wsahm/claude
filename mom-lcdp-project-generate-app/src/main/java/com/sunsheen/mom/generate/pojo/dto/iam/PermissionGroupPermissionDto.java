/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.iam;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年3月12日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionGroupPermissionDto {
	private String code;
	
	private String permissionCode;
	
	private String permissionGroupCode;

}
