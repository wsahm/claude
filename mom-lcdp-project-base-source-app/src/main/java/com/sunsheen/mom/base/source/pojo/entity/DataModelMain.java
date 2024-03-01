package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.Objects;

@Data
public class DataModelMain {
    private String dtmdId;
    private String dtmdName;
    private String dtmdCode;
    private String dtmdDesc;
    private String version;
    private String dtmdStorPath;
    private String dtmdGway;
    private String dtmdAddr;
    private String dtmdRet;
    private String dtmdType;
    private Integer srcCount;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
    @Override
    public boolean equals(Object obj) {
        //比对类型是否一致
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        //比对必要的属性值是否一致
        DataModelMain target = (DataModelMain) obj;
        return  Objects.equals(dtmdCode, target.dtmdCode)
                && Objects.equals(dtmdName, target.dtmdName)
                && Objects.equals(dtmdDesc, target.dtmdDesc)
                && Objects.equals(dtmdAddr, target.dtmdAddr)
                && Objects.equals(dtmdRet, target.dtmdRet)
                && Objects.equals(dtmdType, target.dtmdType)
                && Objects.equals(version, target.version);
    }
}
