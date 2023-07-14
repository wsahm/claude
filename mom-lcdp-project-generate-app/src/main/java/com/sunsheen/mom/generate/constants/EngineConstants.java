/**
 *
 */
package com.sunsheen.mom.generate.constants;

/**
 * @author zhengfan
 * @Data 2023年6月2日
 *
 */
public class EngineConstants {
	/**
	 * @deprecated 保存路径，已未使用
	 */
	public static final String SAVE_PATH = "generate.save-path";
	/**
	 * 工程名
	 */
	public static final String PROJECT_NAME = "projectName";
	public static final String OPERATOR = "operator";
	/**
	 * 文件操作的常量
	 */
	public static final String PROJECT_TYPR = "java";
	/**
	 * 默认包名
	 */
	public static final String DEFAULT_PACKAGE = "com.def.demo";
	/**
	 * 前端所传依赖字段
	 */
	public static final String DEPENDENCIES = "dependencies";
	
	
	/**
	 * 包名
	 */
	public static final String PACKAGE_NAME = "packageName";
	public static final String IMPORTS = "imports";
	public static final String CLASS_NAME = "className";
	public static final String CLASS_MODIFIERS = "classModifiers";
	public static final String CLASS_COMMENT = "classComment";
	
	public static final String ANNOTATION = "annotaion";
	public static final String ANNOTATION_NAME = "annotaionName";
	public static final String ANNOTATION_PAIRS = "annotationPairs";
	public static final String ANNOTATION_PAIRS_KEY = "key";
	public static final String ANNOTATION_PAIRS_VALUE = "value";
	/**
	 * 字段信息
	 */
	public static final String FIELDS = "fields";
	public static final String FIELDS_COMMENT = "fieldComment";
	public static final String FIELDS_MODIFIERS = "fieldModifiers";
	public static final String FIELDS_TYPE = "fieldType";
	public static final String FIELDS_ANNOTATIONS = "fieldAnnotations";
	public static final String FIELDS_INIT = "fieldsInit";
	
	
	public static final String METHOD_COMMENT = "methodComment";
	/**
	 * 方法名
	 */
	public static final String METHOD_NAME = "methodName";
	public static final String METHOD_MODIFIERS = "methodModifiers";
	public static final String METHOD_TYPE = "returnType";
	public static final String METHOD_GLOBAL_FIELDS = "global";
	public static final String METHOD_PARAMETERS = "parameter";
	public static final String METHOD_FIELD_VARIABLES = "variable";
	public static final String METHOD_RETURN_VARIABLES = "return";
	public static final String METHOD_GLOBAL_NAME = "name";
	public static final String METHOD_GLOBAL_VALUE = "value";
	public static final String METHOD_GLOBAL_TYPE = "type";
	public static final String METHOD_GLOBAL_ARRAY = "array";
	
	public static final String METHOD_ANNOTATIONS = "methodAnnotations";
	public static final String METHOD_EXCEPTIONS = "exceptions";
	/**
	 * 节点类型，这些值为常量
	 */
	public static final String METHOD_NODES_START = "start";
	public static final String METHOD_NODES_END = "end";
	public static final String METHOD_NODES_ASSIGNMENT = "assignment";
	public static final String METHOD_NODES_FOR = "loop";
	public static final String METHOD_NODES_FOR_END = "loopEnd";
	public static final String METHOD_NODES_IF = "judge";
	public static final String METHOD_NODES_CUSTOM = "custom";
	public static final String METHOD_NODES_RETURN = "return";
	
	/**
	 * 节点相关信息， 这些是前端数据key
	 */
	public static final String METHOD_NODES = "nodes";
	public static final String METHOD_NODES_TYPE = "type";
	public static final String METHOD_NODES_ID = "id";
	public static final String METHOD_NODES_ARGUMENTS = "arguments";
	public static final String METHOD_NODES_ARGUMENTS_INIT = "init";
	public static final String METHOD_NODES_ARGUMENTS_COMPARE = "compare";
	public static final String METHOD_NODES_ARGUMENTS_UPDATE = "update";
	public static final String METHOD_NODES_ARGUMENTS_KEY = "key";
	public static final String METHOD_NODES_ARGUMENTS_VALUE = "value";
	
	public static final String METHOD_NODES_CONFIG = "config";
	public static final String METHOD_NODES_CONFIG_PARAMS = "params";
	public static final String METHOD_NODES_CONFIG_PARAMS_NAME = "name";
	public static final String METHOD_NODES_CONFIG_PARAMS_VALUE = "value";
	public static final String METHOD_NODES_CONFIG_PARAMS_KEY = "key";
	public static final String METHOD_NODES_CONFIG_PARAMS_VALUETYPE = "valueType";
	/**
	 * 连线相关之线根
	 */
	public static final String METHOD_LINES = "lines";
	public static final String METHOD_LINES_ID = "id";
	public static final String METHOD_LINES_SOURCE = "source";
	public static final String METHOD_LINES_TARGET = "target";
	public static final String METHOD_LINES_CELL = "cell";
	/**
	 * 连线类型
	 */
	public static final String METHOD_LINES_TYPE = "type";
	/**
	 * 连线类型之else，常量
	 */
	public static final String METHOD_LINES_TYPE_ELSE = "else";
	/**
	 * 自定义节点注释
	 */
	public static final String CUSTOM_CODE_LINE_COMMENT = "//";
	public static final String CUSTOM_CODE_BLOCK_COMMENT_PREFIX = "/*";
	public static final String CUSTOM_CODE_BLOCK_COMMENT_SUFFIX = "*/";
	
	/**
	 * 运算符"="
	 */
	public static final String ASSIGN = "=";
	public static final String SPACE = " ";
	/**
	 * 符号 ;
	 */
	public static final String SEMICOLON = ";";
	public static final String BLANK = "";
	public static final String LEFT_BRACKET = "{";
	public static final String RIGHT_BRACKET = "}";
	public static final String LINE_FEED = "\n";
	/**
	 * 匹配一个或多个空格换行符等  [ \f\n\r\t\v] 
	 */
	public static final String REGEX_S = "\\s+";
	
	private EngineConstants() {
		
	}
}
