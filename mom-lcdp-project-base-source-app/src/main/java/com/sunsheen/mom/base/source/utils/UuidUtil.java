package com.sunsheen.mom.base.source.utils;

import java.util.UUID;

public class UuidUtil {
    //获取去除-的uuid
    public String getUUID(){
        UUID uuid = UUID.randomUUID();
        String str = uuid.toString();
        str = str.replaceAll("-", "");

        return str;
    }
}
