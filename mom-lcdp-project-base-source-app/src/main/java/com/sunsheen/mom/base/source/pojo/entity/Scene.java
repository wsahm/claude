package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

@Data
public class Scene implements Serializable {
    private String scenId;
    private String domnId;
    private String scenName;
    private String scenCode;
    private String scenDesc;
    private String scenMobj;
    private String preScenId;
    private String parScenId;
    private String scenStorPath;
    private int scenSeq;
    private String isPub;
    private String version;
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
        Scene scene = (Scene) obj;
//        System.out.println(scenId == scene.scenId);
        return  Objects.equals(scenName, scene.scenName)
                && Objects.equals(scenCode, scene.scenCode)
                && Objects.equals(scenDesc, scene.scenDesc)
                && Objects.equals(version, scene.version);
    }
}
