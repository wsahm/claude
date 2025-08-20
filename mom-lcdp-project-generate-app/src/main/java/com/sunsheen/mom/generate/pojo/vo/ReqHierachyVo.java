/**
 * 
 */
package com.sunsheen.mom.generate.pojo.vo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2025年8月19日
 * @Author zhengfan 需求跨域层次结构JSON
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReqHierachyVo {
	private List<Scene> scenes;
	private List<SceneUnit> sceneUnits;
	private List<Interface> interfaces;
	private List<Role> roles;
	private List<DataObject> businessObject;

	@Data
	@NoArgsConstructor
	public static class Scene {
		private String id;
		private String name;

		private List<String> relatedScenes;
		private String businessDomain;
	}

	@Data
	@NoArgsConstructor
	public static class SceneUnit {
		private String id;
		private String name;

		private List<String> relatedSceneUnits;
		private String relatedScenes;
		private String belongingScene;
		private String sceneUnitType;
		private String role;

		private List<String> objects;
	}

	@Data
	@NoArgsConstructor
	public static class Interface {
		private String url;
		private String name;
		private String protocol = "http";
		private String belongingSceneUnit;
	}

	@Data
	@NoArgsConstructor
	public static class Role {
		private String name;
	}

	@Data
	@NoArgsConstructor
	public static class DataObject {
		private String name;
	}
}
