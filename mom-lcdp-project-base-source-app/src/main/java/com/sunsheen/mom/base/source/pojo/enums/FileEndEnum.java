package com.sunsheen.mom.base.source.pojo.enums;

public enum FileEndEnum {
    INFO(".info"),
    SOURCE(".src"),
    RELATIONSHIP(".iml");

    private final String value;

    private FileEndEnum(String value) {
        this.value = value;
    }

    public static FileEndEnum getByValue(String value) {
        for(FileEndEnum fileEndEnum: FileEndEnum.values()){
            if(value.equals(fileEndEnum.toString())){
                return fileEndEnum;
            }
        }
        return null;
    }

    public String toString() {
        return this.value;
    }
}
