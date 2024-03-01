package com.sunsheen.mom.base.source.pojo.enums;

public enum TsRoleType {
    FIELD("lib_code"),
    SYSADMIN("sysadmin"),
    DEVELOPER("developer"),
    CREATED_BY("created_by");
    private final String value;

    private TsRoleType(String value) {
        this.value = value;
    }

    public static TsRoleType getByValue(String value) {
        for(TsRoleType resLibType: TsRoleType.values()){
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
