/**
 *
 */
package com.sunsheen.mom.base.source.constants;


import com.sunsheen.mom.base.source.pojo.entity.Industry;

import java.util.List;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
public class BaseSourceConstants {

	public static final String HPK_SUFFIX = ".hpk";

	public static final String DEFAULT_ICON_NAME = "defaultIcon.png";

	public final static String DEFAULT_USER = "developer";

	public final static String TEMP_BUCKET = "temp";
	public final static String DOMAIN_BUCKET = "domain";
	public final static String SCENE_BUCKET = "scene";
	public final static String PAGE_BUCKET = "page";
	public final static String SERVICE_BUCKET = "service";
	public final static String SCENE_UNIT_BUCKET = "sceneUnit";
	public final static String RECONSTITUTION_TEMPLATE_BUCKET = "reconstitutionTemplate";
	public final static String ROLE_BUCKET = "role";
	public final static String DATA_BUCKET = "data";
	public final static String PAGE_COMPONENT_BUCKET = "pageComponent";
	public final static String PAGE_FLOW_COMPONENT_BUCKET = "pageFlowComponent";
	public final static String BUSINESS_FLOW_COMPONENT_BUCKET = "businessFlowComponent";
	public final static String BUSINESS_COMPONENT_BUCKET = "businessComponent";
	public final static String SERVICE_FONT_BUCKET = "serviceAssemble";
	public final static String ASSEMBLE_BUCKET = "assemble";
	public final static String DATA_MODEL_BUCKET = "model";
	/**
	 * 构件类型code前缀
	 */
	public final static String COMPONENT_TYPE_CODE_PREFIX = "CMT";
	/**
	 * 服务构件code前缀
	 */
	public final static String SERVICE_ASSEMBLE_CODE_PREFIX = "SC";

	/**
	 * 其它业务域的物质编码
	 */
	public final static String OTHER_DOMAIN_CODE = "YW.1.0006.";
	public final static String OTHER_DOMAIN_NAME = "其他(临时)";
    public final static List<Industry> DEFAULT_INDUSTRY = List.of(new Industry("1", "标准"),
            new Industry("2", "国际标准", "1"));

    /**
     * 创建构件的报告模板
     */
    public static final String COMP_REORT_TEMPLATE = "/template/comp-report-template.docx";
}
