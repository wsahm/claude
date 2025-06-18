/**
 * 
 */
package com.sunsheen.mom.common.pojo.metadata.component;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata.Type;

import lombok.Data;

/**
 * @Date 2025年6月18日
 * @Author zhengfan
 */
@Data
public class PageComponentsMetadata {

	/**
	 * 页面逻辑流关系
	 */
	private List<Script> scripts;

	/**
	 * 页面组件内容
	 */
	private List<Map<String, Object>> page;
	
	@Data
	public static class Script {
		private String functionName;
		private String path;
	}

}
