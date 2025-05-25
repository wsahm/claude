/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.common.pojo.metadata.factory.FactoryProcessMetadata;
import com.sunsheen.mom.generate.pojo.dto.project.node.FactoryProcessDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2025年5月25日
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RenameDto {
	@Schema(title = "工程名字")
	private String projectName;

	@Schema(title = "物资编码")
	private String code;

	@Schema(title = "名称")
	private String name;
}
