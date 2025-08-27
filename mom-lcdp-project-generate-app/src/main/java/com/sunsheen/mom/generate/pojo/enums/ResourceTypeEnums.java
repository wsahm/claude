package com.sunsheen.mom.generate.pojo.enums;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.constants.Constants;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

@Getter
@AllArgsConstructor
public enum ResourceTypeEnums {
    PROJECT("project", "项目", ""),
    ENTERPRISE("enterprise", "企业运营管控", Constants.PRO_ENTERPRISE_VIEW_CODE_PREFIX_PFR),
    SPECIALIZED("specialized", "专业", Constants.PROFESSIONAL_CODE_PREFIX_PRO),
    FACTORY("factory", "工厂", Constants.PRO_FACTORY_CODE_PREFIX_PROF),
    FACTORY_MODEL("factoryModel", "工厂模型", Constants.PRO_FACTORY_MODEL_CODE_PREFIX_PFR),
    FACTORY_VIEW("factoryView", "工厂视图", Constants.PRO_FACTORY_VIEW_CODE_PREFIX_PFR),
    FACTORY_PROCESS("factoryProcess", "工厂业务流程", Constants.PRO_FACTORY_PROCESS_CODE_PREFIX_PFR),
    SCENE("scene", "场景", Constants.SCENE_CODE_PREFIX_CJ),
    SCENE_UNIT("sceneUnit", "场景单元", Constants.SCENE_UNIT_CODE_PREFIX_DY),
    DATA_MODEL("dataModel", "数据模型", Constants.DATA_MODEL_PREFIX_DM),
    DATA_MODEL_JSON("dataModelJson", "数据模型JSON", Constants.DATA_MODEL_JSON_PREFIX_DM),
    PAGE("page", "页面", Constants.PAGE_CODE_PREFIX_PG),
    PAGE_FLOW("pageFlow", "页面逻辑流", Constants.PAGE_FLOW_CODE_PREFIX_PL),
    BUSINESS_COMPONENT("businessComponent", "业务组件", Constants.COMPONENT_CODE_PREFIX_CP),
    SERVICE_ASSEMBLE("serviceAssemble", "服务构件", Constants.SERVICE_ASSEMBLE_CODE_PREFIX_SA),
    ;
    private String code;
    private String name;
    private String resourceCodePrefix;

    public static String findByCode(String code, ResourceTypeEnums resourceTypeEnums) {
        String typeCode = "";
        for (ResourceTypeEnums type : ResourceTypeEnums.values()) {
            if (StrUtil.isNotBlank(type.getResourceCodePrefix())
                    && code.startsWith(type.getResourceCodePrefix())) {
                typeCode = type.getCode();
            }
        }
        if (Objects.nonNull(resourceTypeEnums) && !resourceTypeEnums.equals(ResourceTypeEnums.PROJECT)) {
            typeCode = resourceTypeEnums.getCode();
        }
        if (StrUtil.isBlank(typeCode)) {
            return PROJECT.getCode();
        }
        return typeCode;
    }
}
