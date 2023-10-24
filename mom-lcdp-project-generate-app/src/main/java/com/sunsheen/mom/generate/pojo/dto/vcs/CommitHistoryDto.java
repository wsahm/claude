/**
 * 
 */
package com.sunsheen.mom.generate.pojo.dto.vcs;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type CommitHistory
 * 返回前端数据
 */
@Data
@NoArgsConstructor
public class CommitHistoryDto {
	private String commitTime;

	private String commitMsg;

	private String commitId;
	
	private String branchName;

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
