package com.sunsheen.mom.design.pojo.entity;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * web任务附件数据对象.
 * @author wangwei.
 * @date 2025-06-10.
 **/
@Data

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "MtcTaskFile", description = "任务附件对象")
public class MtcTaskFile implements Serializable {

	@Schema(description = "id")
	private Integer id;

	/**
	 * 任务id
	 */
	@Schema(description = "任务id")
	private String taskId;

	/**
	 * 任务名称
	 */
	@Schema(description = "任务名称")
	private String fileName;

	/**
	 * 路径
	 */
	@Schema(description = "路径")
	private String fileUrl;



}
