package com.sunsheen.mom.generate.pojo.enums.code;

/**
 * 对象目录的,(人,机,料,法,环,外部接口,内部接口,数据对象)的枚举类
 */
public enum ObjectEnums {
    //角色(人)
    role("R"),
    //设备(机)
    equipment("J"),
    //物料(料)
    materiel("L"),
    //法则(法)
    methodology("F"),
    //环境(环)
    environment("H"),
    //外部接口
    out_service("O"),
    //内部接口
    in_service("I"),
    //数据对象
    data("D");

    private String value;

    ObjectEnums(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }


}


