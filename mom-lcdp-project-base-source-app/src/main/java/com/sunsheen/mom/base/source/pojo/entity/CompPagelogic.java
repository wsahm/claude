package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.Objects;

@Data
public class CompPagelogic {
    private String pagelogicId;
    private String pagelogictpId;
    private String parentId;
    private String pagelogicName;
    private String pagelogicCode;
    private String pagelogicView;
    private String pagelogicGrid;
    private String pagelogicDesc;
    private String pagelogicPath;
    private String pagelogicInfo;
    private Double pagelogicVersion;
    private String versionDesc;
    private String haveTopo;
    /**********可视化平台中的参数***********/
    private String methodName;
    private String graphData;
    private String flowArgumentsData;
    private String returnJSON;
    private String judgeIndex;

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
        CompPagelogic pagelogic = (CompPagelogic) obj;
        return  Objects.equals(pagelogicCode, pagelogic.pagelogicCode)
                && Objects.equals(pagelogicName, pagelogic.pagelogicName)
                && Objects.equals(pagelogicDesc, pagelogic.pagelogicDesc)
                && Objects.equals(pagelogicInfo, pagelogic.pagelogicInfo)
                && Objects.equals(pagelogicVersion, pagelogic.pagelogicVersion);
    }
}
