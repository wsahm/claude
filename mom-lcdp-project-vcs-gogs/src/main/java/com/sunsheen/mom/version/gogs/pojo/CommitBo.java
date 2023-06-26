/**
 * 
 */
package com.sunsheen.mom.version.gogs.pojo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.hutool.core.collection.CollUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author zhengfan
 * @Date 2023年6月21日
 * @Type CommitBo
 */
@Setter
@Getter
@ToString
public class CommitBo {
	public static final String PARENTS_URL = "url";
	public static final String PARENT_SHA = "sha";
	
	private String url;
	private String sha;
	@JsonProperty(value = "html_url")
	private String htmlUrl;
	private Map<String, Object> commit;
	private Map<String, Object> author;
	private Map<String, Object> committer;
	private List<Map<String, Object>> parents;
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime*result + Objects.hashCode(getSha());
		return result;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		
		if (obj == null || obj.getClass() != CommitBo.class) {
			return false;
		}
		
		CommitBo otherBo = (CommitBo) obj;
		if (getSha() == null) {
			if (otherBo.getSha() != null) {
				return false;
			}
		} else if (getSha().equals(otherBo.getSha())) {
			return true;
		}
		
		
		return false;
	}
	
	/**
	 * 获取parents中的sha列表
	 * @return
	 */
	public List<String> queryParentsShas() {
		List<String> result = new ArrayList<>();
		if (CollUtil.isEmpty(parents)) {
			return result;
		}
		for (Map<String,Object> map:parents) {
			result.add(map.getOrDefault(PARENT_SHA,"").toString());
		}
		
		return result;
	}
	
}
