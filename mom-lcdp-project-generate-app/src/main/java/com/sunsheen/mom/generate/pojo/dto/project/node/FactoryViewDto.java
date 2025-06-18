/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project.node;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2025年5月16日
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FactoryViewDto {
	@Schema(title = "工程名字")
	private String projectName;

	@Schema(title = "物资编码")
	private String code;

	@Schema(title = "页面")
	private PageConfig page;

	@Data
	public class PageConfig {
		@Schema(title = "页面配置")
		private String pageConfig;
		@Schema(title = "页面名称")
		private String pageName;
	}
}
