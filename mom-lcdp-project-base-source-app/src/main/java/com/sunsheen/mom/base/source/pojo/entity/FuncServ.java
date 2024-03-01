package com.sunsheen.mom.base.source.pojo.entity;

import com.sunsheen.mom.base.source.pojo.metadata.ServiceCompMetadata;
import lombok.Data;

import java.util.List;
import java.util.Objects;

@Data
public class FuncServ {
    private String id;
    private String typeCode;
    private String code;
    private String name;
    private String desc;
    private String url;
    private String args;
    private String ret;
    private Integer downCnt;
    private String storePath;
    private String isPub;
    private Double version;
    private String versionDesc;
    private String hkdasInfo;
    private String createdBy;
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
    private List<ServiceCompMetadata> compServices;
    @Override
    public boolean equals(Object obj) {
        //比对类型是否一致
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        //比对必要的属性值是否一致
        FuncServ funcServ = (FuncServ) obj;
        return  Objects.equals(typeCode, funcServ.typeCode)
                && Objects.equals(code, funcServ.code)
                && Objects.equals(name, funcServ.name)
                && Objects.equals(url, funcServ.url)
                && Objects.equals(args, funcServ.args)
                && Objects.equals(ret, funcServ.ret)
                && Objects.equals(version, funcServ.version);
    }
}
