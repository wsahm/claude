package com.sunsheen.mom.base.source.pojo.enums;

public enum SceneUnitSubFold {
    SCENE_UNIT("page"),
    SCENE_UNIT_LOGIC("page_flow");

    private final String value;

    private SceneUnitSubFold(String value) {
        this.value = value;
    }

    public static SceneUnitSubFold getByValue(String value) {
        for(SceneUnitSubFold sceneSubFold: SceneUnitSubFold.values()){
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
