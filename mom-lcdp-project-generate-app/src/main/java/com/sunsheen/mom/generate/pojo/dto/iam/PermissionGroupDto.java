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
public class PermissionGroupDto {
	private String code;

	private PermissionGroup permissionGroup;

	@Data
	public static class PermissionGroup {
		private String code;

		private String name;

		private String belongto;

		private String ext;

		private int sequence;
	}

}
