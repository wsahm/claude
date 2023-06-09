package com.sunsheen.mom.lcdp.generate.java.pojo;

import java.util.List;

import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.type.ReferenceType;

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
public class MethodMetadata {
	/**
	 * 注释
	 */
	private String blockComment;
	/**
	 * 注解列表，AnnotationExpr为抽象类，有三个不同实现
	 */
	private List<AnnotationExpr> annotations;
	/**
	 * 方法修饰符列表
	 */
	private List<Modifier> modifiers;
	/**
	 * 方法类型
	 */
	//private Type type;
	private String type;
	/**
	 * 方法名
	 */
	private String name;
	/**
	 * 参数列表
	 */
	private List<Parameter> parameters;
	/**
	 * 方法异常列表
	 */
	private List<ReferenceType> methodExceptions;
	/**
	 * 方法体
	 */
	private BlockStmt methodBody;
	

}
