/**
 *
 */
package com.sunsheen.mom.base.source.utils;

import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.base.source.pojo.enums.ResLibType;

/**
 * @author zhengfan
 * @date 2024年4月11日
 */
public class ConvertUtil {
	public static String convertFileSuffixToType(FileSuffixEnum suffixEnum) {
		switch (suffixEnum) {

		case DOMAIN:
			return ResLibType.DOAMIN.getValue();
		case SCENE:
			return ResLibType.SCENE.getValue();
		case SCENE_UNIT:
			return ResLibType.SCENE_UNIT.getValue();
		case OBJ_ROLE:
			return ResLibType.OBJECT_ROLE.getValue();
		case OBJ_DEVICE:
			return ResLibType.OBJECT_DEVICE.getValue();
		case OBJ_METERIAL:
			return ResLibType.OBJECT_MATERIAL.getValue();
		case OBJ_METHOD:
			return ResLibType.OBJECT_METHOD.getValue();
		case OBJ_DATA:
			return ResLibType.OBEJCT_DATA.getValue();
		case OBJ_ENVIRONMENT:
			return ResLibType.OBEJCT_ENVIR.getValue();
		case COMPONENT_PAGE:
			return ResLibType.PAGE_COMP.getValue();
		case COMPONENT_PAGELOGIC:
			return ResLibType.PAGE_LOGIC_COMP.getValue();
		case COMPONENT_SERVICE:
			return ResLibType.SERVICE.getValue();
		case COMPONENT_BUSLOGIC:
			return ResLibType.BUSI_LOGIC_COMP.getValue();
		case SERVICE:
			return ResLibType.SERVICE.getValue();
		case DATA_MODEL:
			return ResLibType.DATA_MODEL.getValue();
		case PAGE:
			return ResLibType.PAGE.getValue();
		case PAGELOGIC:
			return ResLibType.PAGE_LOGIC.getValue();
		default:
			return null;
		}
	}

	public static String convertFileSuffixToType(String suffix) {
		return null;
	}

}
