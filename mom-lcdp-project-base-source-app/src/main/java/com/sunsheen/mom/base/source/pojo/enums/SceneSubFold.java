package com.sunsheen.mom.base.source.pojo.enums;

public enum SceneSubFold {
    SUB_SCENE("sub_scene"),
    SCENE_PRIMARY_OBJECT("biz_object"),
    SCENE_FLOW("flow"),
    SCENE_UNIT("scene_unit"),
//    SCENE_UNIT_LOGIC("scene_unit"),
    SCENE_BUSINIESS_LOGIC("biz_flow"),
    SCENE_OBJECT("object"),
    SCENE_OBJECT_ROLE("object/role"),
    SCENE_OBJCECT_MODEL("object/data"),
    SCENE_OBJECT_SERVICE_INNER("object/in_service"),
    SCENE_OBJECT_SERVICE_OUTSIDE("object/out_service"),
    SCENE_DATA_MODEL("data_model");



//    SCENE_PAGE_LOGIC_BUSINESS(".business"),
//    SCENE_PAGE_LOGIC_BUSINESS_FILE(".business/.page_pageflow.iml");

    private final String value;

    private SceneSubFold(String value) {
        this.value = value;
    }

    public static SceneSubFold getByValue(String value) {
        for(SceneSubFold sceneSubFold:SceneSubFold.values()){
            if(value.equals(sceneSubFold.toString())){
                return sceneSubFold;
            }
        }
        return null;
    }

    public String toString() {
        return this.value;
    }
}
