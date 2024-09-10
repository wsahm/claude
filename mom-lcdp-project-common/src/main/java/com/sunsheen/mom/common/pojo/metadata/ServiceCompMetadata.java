/**
 *
 */
package com.sunsheen.mom.common.pojo.metadata;

import java.util.List;

import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;

import lombok.Data;

/**
 * @author zhengfan
 * @date 2024年9月9日 服务构件  继承ABaseComponent的类中构件，该构件上传下载或许不再通用？
 */
@Data
public class ServiceCompMetadata
		extends BaseMetadata<BaseMetadata.Meta, BaseMetadata.Reference, ServiceCompMetadata.Source> {

	@Data
	public static class Source extends BaseMetadata.Source {
		private String id;
		private String classname;
		private String componentName;

		private List<Parameter> params;

		private List<Qualifier> qualifiers;

		private List<Return> returns;

		private Comment comment;

		private BixComponentPackage bixComponentPackage;
	}

	@Data
	public static class Parameter {
		private String name;
		private String comment;
		private String tipconfig;
		private String allowNull;
		private String id;
		private String type;
	}

	@Data
	public static class Qualifier {
		private String id;
		private String type;
		private String value;
		private String name;
		private String classname;

	}

	@Data
	public static class Return {
		private String id;
		private String type;
		private String name;
		private String classname;
	}

	@Data
	public static class Comment {
		private String key;
		private String type;
		private String name;
		private String classname;
		private String display;
		private String memo;
		private String version;
	}

	@Data
	public static class BixComponentPackage {
		private String type;
		private String dirName;
	}

}
