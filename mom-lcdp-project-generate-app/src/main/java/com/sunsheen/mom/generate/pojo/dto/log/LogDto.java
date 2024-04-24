/**
 *
 */
package com.sunsheen.mom.generate.pojo.dto.log;

import com.sunsheen.mom.generate.pojo.enums.log.FileTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogOperationEnums;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月24日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogDto {
	/**
	 * 操作者
	 */
	private String account;
	/**
	 * 操作时间,时间戳
	 */
	private long time;

	/**
	 * 项目名
	 */
	private String projectName;

	/**
	 * 标识
	 */
	private String code;

	/**
	 * 操作文件类型， 场景，场景单元，页面，页面逻辑流
	 */
	private FileTypeEnums fileTypeEnums;

	/**
	 * 操作
	 */
	private LogOperationEnums operationEnums;

}
