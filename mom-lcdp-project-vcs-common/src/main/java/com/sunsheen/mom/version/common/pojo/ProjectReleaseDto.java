/**
 * 
 */
package com.sunsheen.mom.version.common.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @Date 2023年10月8日
 * @Type ProjectReleaseDto
 */
@Data
@NoArgsConstructor
public class ProjectReleaseDto {
	/**
	 * 标签指向的提交id
	 */
	private String commitId;
	/**
	 * 标签id
	 */
	private String tagId;
	/**
	 * 版本名
	 */
	private String tagName;
	/**
	 * 描述
	 */
	private String description;
	/**
	 * 基准分支
	 */
	private String branchName;
	/**
	 * 创建时间戳
	 */
	private long date;

	private Author author;

	@Data
	@NoArgsConstructor
	public static class Author {
		private String account;

		private String avatarUrl;
	}

	/**
	 * 会覆盖lombok生成的
	 * 
	 * @return
	 */
	public Author getAuthor() {
		if (author == null) {
			author = new Author();
			return author;
		}
		return author;
	}
}
