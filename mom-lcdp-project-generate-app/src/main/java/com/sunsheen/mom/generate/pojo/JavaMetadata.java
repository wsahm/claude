package com.sunsheen.mom.generate.pojo;

import java.util.List;

import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.expr.AnnotationExpr;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
/**
 * 
 * @author zhengfan
 * @Data 2023年5月31日
 * 现未考虑内部类，一个文件多个类的情况
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class JavaMetadata {
	/**
	 * 工程名
	 */
	private String projectName;
	/**
	 * 存储路径
	 */
	private String savePath;
	/**
	 * 包名
	 */
	private String packageName;
	/**
	 * 引入类或接口列表,
	 */
	private List<ImportDeclaration> imports;
	/**
	 * 类注释
	 */
	private String classBlockComment;
	/**
	 * 类修饰符列表
	 */
	private List<Modifier.Keyword> classModifiers;
	/**
	 * 类注解列表
	 */
	private List<AnnotationExpr> classAnnotations;
	/**
	 * 类名
	 */
	private String className;
	/**
	 * 类具有的字段列表
	 */
	private List<FieldMetadata> fieldDetails;
	/**
	 * 类具有的方法列表
	 */
	private List<MethodMetadata> methodDetails;
	/**
	 * 业务逻辑流的第三方依赖列表
	 */
	private List<DependencyMetadata> denpendencyMetadatas;
	
}
