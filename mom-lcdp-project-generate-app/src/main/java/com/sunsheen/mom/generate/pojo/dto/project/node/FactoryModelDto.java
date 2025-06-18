/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project.node;

import com.sunsheen.mom.common.pojo.metadata.factory.FactoryModelMetadata;
import com.sunsheen.mom.common.pojo.metadata.factory.FactoryProcessMetadata;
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
public class FactoryModelDto {
	@Schema(title = "工程名字")
	private String projectName;

	@Schema(title = "物资编码")
	private String code;

	@Schema(title = "名称")
	private String name;

	@Schema(title = "描述")
	private String describe;

	@Schema(title = "创建人")
	private String creator;

	@Schema(title = "内容json")
	private String content;
}
