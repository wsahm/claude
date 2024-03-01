package com.sunsheen.mom.base.source.pojo.enums;

public enum ResLibType {
    DOAMIN("domain"),
    DOAMIN_TEXT("域"),
    SUB_DOMAIN("sub_domain"),
    SUB_DOMAIN_TEXT("子域"),
    SCENE("scene"),
    SCENE_TEXT("场景"),
    SUB_SCENE("sub_scene"),
    SUB_SCENE_TEXT("子场景"),
    SCENE_UNIT("sceneunit"),
    SCENE_UNIT_TEXT("场景单元"),
    PAGE("page"), PAGE_TEXT("页面"),
    PAGE_LOGIC("pagelogic"), PAGE_LOGIC_TEXT("页面逻辑流"),
    COMP_TYPE("comptype"),
    PAGE_LOGIC_COMP("pagelogiccomp"), PAGE_LOGIC_COMP_TEXT("页面逻辑流构件"),
    PAGE_COMP("pagecomp"), PAGE_COMPONENT_TEXT("页面组件"),
    SERV_COMP("servcomp"), SERVICE_COMPONENT_TEXT("服务构件"),
    BUSI_LOGIC_COMP("busilogiccomp"), BUSI_LOGIC_TEXT("业务逻辑流构件"),
    OBJECT("object"),OBJECT_TEXT("对象"),
    OBJECT_ROLE("role"),OBJECT_ROLE_TEXT("对象-人"),
    OBJECT_DEVICE("device"),OBJECT_DEVICE_TEXT("对象-机"),
    OBJECT_MATERIAL("material"), OBJECT_MATERIAL_TEXT("对象-料"),
    OBJECT_METHOD("method"), OBJECT_METHOD_TEXT("对象-法"),
    OBEJCT_ENVIR("environment"),OBEJCT_ENVIR_TEXT("对象-环"),
    OBEJCT_DATA("data"),OBEJCT_DATA_TEXT("数据对象"),
    SERVICE("service"),SERVICE_TEXT("服务"),
    DEV_COMPONENT("component"),DEV_COMPONENT_TEXT("开发构件"),
    DEV_CODING("coding"),DEV_CODING_TEXT("代码"),
    DATA_MODEL("datamodel"),DATA_MODEL_TEXT("数据模型");
    private final String value;

    private ResLibType(String value) {
        this.value = value;
    }

    public static ResLibType getByValue(String value) {
        for(ResLibType resLibType:ResLibType.values()){
            if(value.equals(resLibType.toString())){
                return resLibType;
            }
        }
        return null;
    }

    public String toString() {
        return this.value;
    }

}
