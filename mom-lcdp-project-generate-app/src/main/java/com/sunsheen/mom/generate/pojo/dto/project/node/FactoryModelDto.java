/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.project.node;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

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

    private Map<String, Object> camera;
    private Map<String, Object> back;


	public FactoryModelDto(String projectName, String code) {
		this.projectName = projectName;
		this.code = code;
	}
    public FactoryModelDto(String projectName, String code, Map<String, Object> camera) {
        this.projectName = projectName;
        this.code = code;
        this.camera = camera;
    }
}
