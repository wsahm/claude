package com.sunsheen.mom.generate.pojo.dto.pm;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class DefinitionDto {
	private String uniquekey;
	private String name;
	private Integer version;
	private String id;
	private String content;
	private String description;
	private Integer state;
	private String type;
	private Map<String, Object> params;
	private String code;

	@Data
	public static class DefinitionContentDto {

		private String uniquekey;
		private String name;
		private Integer initNum;
		private Map<String, NodeDto> nodes;
		private Map<String, LineDto> lines;
		private Map<String, Object> areas;
		private ConfigDto config =  new ConfigDto();
	}

	@Data
	public static class NodeDto {
		private String key;
		private String name;
		private Integer left;
		private Integer top;
		private String type;
		private String width = "60";
		private String height = "48";
		/**
		 * 是否显示提示信息
		 */
		private Boolean alt = true;

		/**
		 * 节点运行模式，默认:0-同步；1-异步
		 */
		private Integer mode = 0;

		private String description;

		private NodeConfigDto config;
	}

	@Data
	public static class LineDto {
		/**
		 * 连线类型
		 */
		private String type = "sl";
		private String from;
		private String to;
		private String name;
		/**
		 * 连线名称的坐标。labelPosition
		 */
		private String lp;
		/**
		 * 连线模式。common-一般、loop-循环
		 */
		private String mode = "common";
		private Boolean alt = true;

	}

	@Data
	public static class NodeConfigDto {
		private List<Map<String, Object>> params = new ArrayList<>();
	}

	@Data
	private static class ConfigDto {
		private Integer completeStatus = 1;
		private Integer completeCallback = 2;
		private List<Object> selectedNodes = new ArrayList<>();
	}
}
