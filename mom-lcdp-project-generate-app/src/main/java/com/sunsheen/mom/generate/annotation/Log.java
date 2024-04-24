package com.sunsheen.mom.generate.annotation;

import java.lang.annotation.*;

import com.sunsheen.mom.generate.pojo.enums.log.FileTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogOperationEnums;

@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
	/**
	 * 操作文件类型
	 */
	FileTypeEnums type() default FileTypeEnums.SCENE;

	/**
	 * 操作行为
	 */
	LogOperationEnums operation() default LogOperationEnums.ADD;

	String msg() default "";
	
	/**
	 * 启用日志记录
	 */
	boolean validated() default true;
}
