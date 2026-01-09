package com.sunsheen.mom.common.pojo.metadata;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

@Data
public class SceneFlowMetadata {

	private Map<String, Node> nodes = new HashMap<>();

	private Map<String, Line> lines = new HashMap<>();
    private Map<String, Object> transform = new HashMap<>();

	@Data
	public static class Node {
		private String nodeType;
		private Position position;
		private Parameter data;

	}

	@Data
	public static class Position {
		private Integer x;

		private Integer Y;
	}

	@Data
	public static class Parameter {
		private String code;
		private String name;
		private Map<String, Object> contextMenu;
	}

	@Data
	public static class Line {
		private Point from;

		private Point to;

		private String label;
	}

	@Data
	public static class Point {
		private String cell;

		private String port;
	}
}
