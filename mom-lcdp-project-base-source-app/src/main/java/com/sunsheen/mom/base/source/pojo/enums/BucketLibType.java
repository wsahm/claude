package com.sunsheen.mom.base.source.pojo.enums;

public enum BucketLibType {
    TEMP_BUCKET("tempbucket"),
    DOMAIN_BUCKET("domainbucket"),
    SCENE_BUCKET("scenebucket"),
    PAGELOGIC_BUCKET("pagelogicbucket"),
    SCENEUNIT_BUCKET("sceneunitbucket"),
    ROLE_BUCKET("rolebucket"),
    DATA_BUCKET("databucket"),
    CODING_BUCKET("codingbucketLOGIC"),
    PAGECOMP_BUCKET("pagecompbucket"),
    PAGELOGICCOMP_BUCKET("pagelogiccompbucket"),
    BUSILOGIC_BUCKET("busilogicbucket"),
    BUSILOGICCOMP_BUCKET("busilogiccompbucket"),
    SERVCOMP_BUCKET("servcompbucket"),
    DEVICE_BUCKET("devicebucket"),
    MATERIAL_BUCKET("materialbucket"),
    METHOD_BUCKET("methodbucket"),
    ENVIRONMENT_BUCKET("environmentbucket"),
    SERVICE_BUCKET("servicebucket"),
    PAGE_BUCKET("pagebucket"),
    NPM_CODE_BUCKET("npmcodebucket"),
    COMP_TYPE_BUCKET("comptypebucket"),
    USER_ICON_BUCKET("usericonbucket"),
    DATA_MODEL("datamodelbucket");
    private final String value;

    private BucketLibType(String value) {
        this.value = value;
    }

    public String toString() {
        return this.value;
    }

    public static BucketLibType getByValue(String value) {
        for(BucketLibType bucketLibType:BucketLibType.values()){
            if(value.equals(bucketLibType.toString())){
                return bucketLibType;
            }
        }
        return null;
    }
    public static BucketLibType getByContainsValue(String value) {
        for(BucketLibType bucketLibType:BucketLibType.values()){
            if(bucketLibType.toString().equals(value+"bucket")||bucketLibType.toString().endsWith(value+"bucket")){
                return bucketLibType;
            }
        }
        return null;
    }
}
