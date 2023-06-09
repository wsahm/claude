package com.sunsheen.mom.lcdp.generate.java.pojo;

import java.util.List;

import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.expr.AnnotationExpr;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
/**
 * 
 * @author zhengfan
 * @Data 2023年6月1日
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class FieldMetadata {
	/**
	 * 注释
	 */
	private String blockComment;
	/**
	 * 注解列表，AnnotationExpr为抽象类，有三个不同实现
	 */
	private List<AnnotationExpr> annotations;
	/**
	 * 字段名
	 */
	private String name;
	/**
	 * 字段修饰符列表
	 */
	private List<Modifier> modifiers;
	/**
	 * 字段类型
	 */
	//private Type type;
	private String type;
	/**
	 * 初始值
	 */
	//private Expression initializer;
	private String initializer;
}
