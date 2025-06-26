package com.sunsheen.mom.generate.pojo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhengfan
 * @date 2025年2月26日
 */
@Data
public class HearkenComponentItem {
	
	private String id;

	private String dirname;

	private String classname;
	
	private String packagename;
	
	private String componentName;
	
	private boolean hasDemo = false;

	@JsonProperty("Qualifier")
	private List<Qualifier> Qualifier;

	@JsonProperty("Component")
	private Component Component;

	@JsonProperty("Params")
	private List<Param> Params;

	@JsonProperty("Returns")
	private List<Return> Returns;
	
	@JsonProperty("Maven")
	private Maven Maven = new Maven();

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Maven {
		/**
		 * maven坐标信息
		 */
		private String groupId;
		
		private String artifactId;
		
		private String version;
	}
	
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Qualifier {
		private String type;
		private String name;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Component {
		private String name;
		private String display;
		private String version;
		private String keyvalue;
		private String memo;
		private String type;
		private String url;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Param {
		private String type;

		private String name;

		private String comment;
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Return {
		private String type;

		private String name;

		private String comment;
	}

}
