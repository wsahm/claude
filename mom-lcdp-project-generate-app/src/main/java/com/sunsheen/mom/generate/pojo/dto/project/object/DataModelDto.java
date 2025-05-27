/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project.object;

import java.util.List;

import com.sunsheen.mom.common.pojo.metadata.DataModelMetadata;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2025年4月15日
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataModelDto {
	@Schema(title = "工程名字")
	private String projectName;

	@Schema(title = "物资编码")
	private String code;

	@Schema(title = "名称")
	private String name;

	@Schema(title = "文件名")
	private String fileName;

	@Schema(title = "描述")
	private String describe;

	@Schema(title = "创建人")
	private String creator;

	@Schema(title = "数据模型所关联的数据")
	private List<String> reference;

	@Schema(title = "所属模块，新增或修改时传入")
	private String unit;

	/**
	 * @see {@link #DataModelUpdateEnums}
	 */
	@Schema(title = "修改时的模式，覆盖或新建文件")
	private String updMode;

	@Schema(title = "数据内容")
	private DataModelMetadata.Source source;
}
