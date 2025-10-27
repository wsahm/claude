package com.sunsheen.mom.common.pojo.metadata;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * 页面逻辑流文件格式定义
 */

@Data
public class PageFlowMetadata
		extends BaseMetadata<PageFlowMetadata.Meta, PageFlowMetadata.Reference, PageFlowMetadata.Source> {

	@Data
	public static class Meta extends BaseMetadata.Meta {

	}

    @Data
    public static class Reference extends BaseMetadata.Reference {
        /**
         * 引用的页面
         */
		private Set<String> refPages;
		/**
		 * 主业务域
		 */
		private String mainBizDomain;
		/**
		 * 主业务域类型
		 */
		private String mainBizDomainType;
	}

	@Data
	public static class Source extends BaseMetadata.Source {
		/**
		 * 来源
		 */
		private String original;
		/**
		 * 节点
		 */
		private List<Node> nodes = new ArrayList<>();
		/**
		 * 线
		 */
		private List<Line> edges = new ArrayList<>();
		/**
		 * 转义后js内容
		 */
		private String content;

		/**
		 * 参数
		 */
		private List<Map<String, Object>> parameters = new ArrayList<>();
		/**
		 * 引用的其他逻辑流
		 */
		private List<RefFlow> pageFlows = new ArrayList<>();
	}

    @Data
    public static class RefFlow {
        /**
         * 引用的逻辑流所在页面
         */
        private String page;
        /**
         * 引用的逻辑流
         */
        private String pflow;
    }

	@Data
	public static class Node {
		private String id;
		private String type;
		private Map<String, Object> dimensions;
		private Map<String, Object> computedPosition;
		private Map<String, Object> handleBounds;

		private boolean selectable;

		private boolean selected;
		private boolean dragging;
		private boolean resizing;
		private boolean initialized;
		@JsonProperty("isParent")
		private boolean isParent;
		private Map<String, Object> position;
		private Map<String, Object> data;
		private Map<String, Object> events;
	}

	@Data
	public static class Line {
		private String id;
		private String type;
		private String source;
		private String target;
		private String sourceHandle;
		private String targetHandle;
		private boolean selectable;
		private String label;
		private Map<String, Object> data;
		private Map<String, Object> events;
		private Map<String, Object> sourceNode;
		private Map<String, Object> targetNode;
		private Float sourceX;
		private Float sourceY;
		private Float targetX;
		private Float targetY;

	}
	
}
