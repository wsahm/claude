package com.sunsheen.mom.design.util;

public class DataModelTypeConvertUtil {
    public static String convert(String type){
        switch (type) {
            case "VARCHAR":
                return "VARCHAR";
            case "INTEGER":
                return "INT";
            case "TEXT":
                return "VARCHAR";
            case "DATE":
                return "VARCHAR";
            case "DATETIME":
                return "VARCHAR";
            case "BOOLEAN":
                return "VARCHAR";
            case "数字":
                return "INT";
            case "文字":
                return "VARCHAR";
            case "附件":
                return "VARCHAR";
            case "日期":
                return "VARCHAR";
            default:
                return "VARCHAR";
        }
    }
}
