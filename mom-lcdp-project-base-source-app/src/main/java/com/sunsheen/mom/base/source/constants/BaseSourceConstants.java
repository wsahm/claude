/**
 *
 */
package com.sunsheen.mom.base.source.constants;

import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;

/**
 * @author zhengfan
 * @date 2024年4月8日
 */
public class BaseSourceConstants {
	public static final String DISK = "disk";
	public static final String MINIO = "minio";
	
	public static final String ZIP_SUFFIX = ".hpk";
	public static final String HPK_SUFFIX = ".hpk";

	public static final Double ADD_VERSION = 0.01d;

	public static final String INIT_VERSION = "1.00";

	public static final String INFO_SUFFIX = ".info";

	public static final String PAGE_COMP_SUFFIX = FileSuffixEnum.COMPONENT_PAGE.toString() + INFO_SUFFIX;

	public static final String DOMAIN = "domain";
	public static final String SCENE = "scene";
	public static final String SCENE_UNIT = "sceneunit";
	public static final String PAGE = "page";
	public static final String DATA = "data";
	public static final String ROLE = "role";
	public static final String PAGE_COMP = "pagecomp";
	public static final String PAGE_LOGIC = "pagelogic";
	public static final String PAGE_LOGIC_COMP = "pagelogiccomp";
	public static final String SERVICE = "service";
	public static final String SERVICE_COMP = "servcomp";
	public static final String DATA_MODEL = "datamodel";
	public static final String BUSINESS_LOGIC = "busilogiccomp";

}
