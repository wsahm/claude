package com.sunsheen.mom.generate.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogAopEnums;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;

/**
 * @author Administrator
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
	public static final String MODE_FILE = "file";
	
	public static final String MODE_VCS = "vcs";

    String MODE_DB = "db";
	
	String pattern() default "${date} ${projectName} ${main} ${account} ${msg} ${code}\n";
	
	String msg() default "";
	
	/**
	 * 前置或后置
	 */
	LogAopEnums interceptor() default LogAopEnums.BEFORE;
	
	/**
	 * 启用日志记录
	 */
	boolean validated() default true;
	
	String[] mode() default {Log.MODE_DB};

    /**
     * 类型
     * @return
     */
    OperateLogTypeEnums type() default OperateLogTypeEnums.CREATE;

    /**
     * 操作资源的code的字段 名
     */
    String codeFieldName() default "code";

    /**
     * 操作资源的类型
     */
    ResourceTypeEnums resourceType() default ResourceTypeEnums.PROJECT;
}
