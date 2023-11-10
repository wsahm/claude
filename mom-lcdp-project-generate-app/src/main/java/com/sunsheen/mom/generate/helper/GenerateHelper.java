/**
 *
 */
package com.sunsheen.mom.generate.helper;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.regex.Matcher;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.type.ReferenceType;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.sunsheen.mom.generate.pojo.metadata.engine.FieldMetadata;
import com.sunsheen.mom.generate.pojo.metadata.engine.JavaMetadata;
import com.sunsheen.mom.generate.pojo.metadata.engine.MethodMetadata;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Data 2023年6月1日
 *
 */
public class GenerateHelper {
	private GenerateHelper() {
		throw new IllegalStateException("该类不能被实例化");
	}
	/**
	 * 根据java元数据对象创建java文件
	 * @param code
	 * @return
	 * @throws FileNotFoundException
	 */
	public static File genarateJavaSourceCode(JavaMetadata code) throws FileNotFoundException {
		String packageName = code.getPackageName();
		String className = code.getClassName();
		String classBlockComment = code.getClassBlockComment();
		List<ImportDeclaration> importDeclarations = code.getImports();
		List<AnnotationExpr> classAnnotations = code.getClassAnnotations();
		List<Modifier.Keyword> classModifierList = code.getClassModifiers();
		String basePath = code.getSavePath();

		if (CharSequenceUtil.isEmpty(basePath)) {
			basePath = "src/main/java/";
		}
		String filePath = basePath + packageName.replace(".", Matcher.quoteReplacement(File.separator)) + File.separator + className + ".java";
		CompilationUnit cu;
		File file = new File(filePath);
		boolean isExist = false && file.exists();
		// 存在
		if (isExist) {
			cu = StaticJavaParser.parse(file);
			cu.accept(new VoidVisitorAdapter<Void>() {
				@Override
				public void visit(ClassOrInterfaceDeclaration cls, Void arg) {
					super.visit(cls, arg);
					dealClassOrInterfaceDeclaration(cls, className, classModifierList, classAnnotations,
							classBlockComment);
				}

			}, null);
		} else {
			cu = new CompilationUnit(filePath);
			ClassOrInterfaceDeclaration cls = new ClassOrInterfaceDeclaration();
			dealClassOrInterfaceDeclaration(cls, className, classModifierList, classAnnotations, classBlockComment);

			cu.setTypes(new NodeList<>(cls));
		}
		if (CharSequenceUtil.isNotEmpty(packageName)) {
			cu.setPackageDeclaration(packageName);
		}	

		if (CollUtil.isNotEmpty(importDeclarations)) {
			cu.setImports(new NodeList<>(importDeclarations));
		}
		setField(cu, className, code.getFieldDetails());
		setMethod(cu, className, code.getMethodDetails(), !isExist);
		
		return FileUtil.writeString(cu.toString(), new File(filePath), "utf-8");
	}

	/**
	 * 处理类声明
	 * 
	 * @param cls
	 * @param className         类名
	 * @param classModifierList 修饰符列表
	 * @param classAnnotations  类注解列表
	 * @param classBlockComment 类注释
	 */
	private static void dealClassOrInterfaceDeclaration(ClassOrInterfaceDeclaration cls, String className,
			List<Modifier.Keyword> classModifierList, List<AnnotationExpr> classAnnotations, String classBlockComment) {
		cls.setName(className);
		Modifier.Keyword[] classModifiers = new Modifier.Keyword[classModifierList.size()];
		cls.setModifiers(classModifierList.toArray(classModifiers));

		if (CollUtil.isNotEmpty(classAnnotations)) {
			cls.setAnnotations(new NodeList<>(classAnnotations));
		}
		if (CharSequenceUtil.isNotEmpty(classBlockComment)) {
			cls.setBlockComment(classBlockComment);
		}
	}

	/**
	 * 字段
	 * 
	 * @param cu
	 * @param className    类名
	 * @param fieldDetails 字段列表
	 */
	private static void setField(CompilationUnit cu, String className, List<FieldMetadata> fieldDetails) {
		cu.accept(new VoidVisitorAdapter<Void>() {
			@Override
			public void visit(ClassOrInterfaceDeclaration cls, Void arg) {
				super.visit(cls, arg);
				if (className.equals(cls.getNameAsString())) {
					// 移除所有字段：lambda表达式对象方法引用方式，相当于引用了BodyDeclaration的isFieldDeclaration()方法 
					// 也可member ->member.isFieldDeclaration()
					cls.getMembers().removeIf(BodyDeclaration::isFieldDeclaration);
					if (CollUtil.isEmpty(fieldDetails)) {
						return ;
					}
					for (FieldMetadata fieldDetail : fieldDetails) {
						String blockComment = fieldDetail.getBlockComment();
						List<AnnotationExpr> annotationExprs = fieldDetail.getAnnotations();
						List<Modifier> modifiers = fieldDetail.getModifiers();
						FieldDeclaration fieldDeclaration = new FieldDeclaration();
//						VariableDeclarator variable = new VariableDeclarator(fieldDetail.getType(),
//								fieldDetail.getName());
						VariableDeclarator variable = new VariableDeclarator();
						variable.setName(fieldDetail.getName());
						variable.setType(fieldDetail.getType());
						fieldDeclaration.getVariables().add(variable);
						// Expression initializer = fieldDetail.getInitializer();
						String initializer = fieldDetail.getInitializer();
						if (initializer != null) {
							variable.setInitializer(initializer);
						}					
						if (CharSequenceUtil.isNotEmpty(blockComment)) {
							fieldDeclaration.setBlockComment(blockComment);
						}
						if (CollUtil.isNotEmpty(annotationExprs)) {
							fieldDeclaration.setAnnotations(new NodeList<>(annotationExprs));
						}
						if (CollUtil.isNotEmpty(modifiers)) {
							fieldDeclaration.setModifiers(new NodeList<>(modifiers));
						}
						cls.addMember(fieldDeclaration);
					}
				}
			}
		}, null);
	}

	/**
	 * 设置方法
	 * 
	 * @param cu
	 * @param className     类名
	 * @param methodDetails 方法列表
	 * @param isAdd         是否新增
	 */
	private static void setMethod(CompilationUnit cu, String className, List<MethodMetadata> methodDetails,
			boolean isAdd) {
		if (CollUtil.isEmpty(methodDetails)) {
			return;
		}
		cu.accept(new VoidVisitorAdapter<Void>() {
			@Override
			public void visit(ClassOrInterfaceDeclaration cls, Void arg) {
				super.visit(cls, arg);
				if (className.equals(cls.getNameAsString())) {
					if (CollUtil.isEmpty(methodDetails)) {
						return ;
					}
					for (MethodMetadata methodDetail : methodDetails) {
						String methodName = methodDetail.getName();
						MethodDeclaration methodDeclaration;
						if (isAdd) {
							methodDeclaration = new MethodDeclaration();
							cls.addMember(methodDeclaration);
						} else {
							// 先不考虑方法名相同 此种方式可行，因为该不可变列表存的是对象地址
							List<MethodDeclaration> methodDeclarations = cls.getMethodsByName(methodName);
							// 为空跳过
							if (CollUtil.isEmpty(methodDeclarations)) {
								continue;
							}
							methodDeclaration = methodDeclarations.get(0);
						}
						String blockComment = methodDetail.getBlockComment();
						List<AnnotationExpr> annotations = methodDetail.getAnnotations();
						List<Modifier> modifiers = methodDetail.getModifiers();
						List<Parameter> parameters = methodDetail.getParameters();
						List<ReferenceType> exceptions = methodDetail.getMethodExceptions();
						BlockStmt methodBody = methodDetail.getMethodBody();

						methodDeclaration.setName(methodDetail.getName());
						methodDeclaration.setType(methodDetail.getType());
						if (CharSequenceUtil.isNotEmpty(blockComment)) {
							methodDeclaration.setBlockComment(blockComment);
						}
						if (CollUtil.isNotEmpty(annotations)) {
							methodDeclaration.setAnnotations(new NodeList<>(annotations));
						}
						if (CollUtil.isNotEmpty(modifiers)) {
							methodDeclaration.setModifiers(new NodeList<>(modifiers));
						}
						if (CollUtil.isNotEmpty(parameters)) {
							methodDeclaration.setParameters(new NodeList<>(parameters));
						}
						if (CollUtil.isNotEmpty(exceptions)) {
							methodDeclaration.setThrownExceptions(new NodeList<>(exceptions));
						}
						if (methodBody != null) {
							methodDeclaration.setBody(methodBody);
						}
					}
				}
			}
		}, null);
	}
}
