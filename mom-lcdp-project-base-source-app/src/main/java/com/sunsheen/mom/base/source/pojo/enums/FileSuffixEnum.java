package com.sunsheen.mom.base.source.pojo.enums;

public enum FileSuffixEnum {
    OBJ_ROLE(".role"),
    OBJ_DEVICE(".devc"),
    OBJ_METERIAL(".metr"),
    OBJ_DATA(".data"),
    OBJ_METHOD(".meth"),
    OBJ_ENVIRONMENT(".envr"),
    DOMAIN(".domn"),
    SCENE(".scen"),
    SCENE_UNIT(".unit"),
    SERVICE(".serv"),
    COMPONENT_PAGE(".pcom"),
    COMPONENT_PAGELOGIC(".lcom"),
    COMPONENT_BUSLOGIC(".bcom"),
    COMPONENT_SERVICE(".scom"),
    DATA_MODEL(".dtmd"),
    PAGE(".page"),
    PAGELOGIC(".pflo");

    private final String value;

    private FileSuffixEnum(String value) {
        this.value = value;
    }

    public static FileSuffixEnum getByValue(String value) {
        for(FileSuffixEnum suffixEnum:FileSuffixEnum.values()){
            if(value.equals(suffixEnum.toString())){
                return suffixEnum;
            }
        }
        return null;
    }
    public static FileSuffixEnum getByContainsValue(String value) {
        for(FileSuffixEnum suffixEnum:FileSuffixEnum.values()){
            if(value.contains(suffixEnum.toString())){
                return suffixEnum;
            }
        }
        return null;
    }

    public String toString() {
        return this.value;
    }
}
