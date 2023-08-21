package com.sunsheen.mom.generate.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectDto
 */
@Data
@AllArgsConstructor
public class ProjectOperateDto {

	/**
	 * 文件本体
	 */
	private MultipartFile file;

	/**
	 * 项目类型 java或者react
	 */
	private String projectType;

	/**
	 * 项目名称
	 */
	private String projectName;

	/**
	 * 项目包、文件夹名
	 */
	private String folder;

	/**
	 * 处理方案 含有 delete add update replace(只针对react,替换压缩包)
	 */
	private String operate;
}
