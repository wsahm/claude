package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Data
public class CompPage {
    private String pageId;
    private String parentId;
    private String pageName;
    private String pageCode;
    private String pageView;
    private String pageGrid;
    private String pageDesc;
    private String pageUse;
    private String pageDemo;
    private String pagePath;
    private String pageInfo;
    private Double pageVersion;
    private String versionDesc;
    private String pageType;
    private String npmAddr;
    private String orgCodeAddr;
    private String isPage;
    private String haveTopo;
    /**********可视化平台中的参数***********/
    private String methodName;
    private String graphData;
    private String flowArgumentsData;
    private String returnJSON;
    private String judgeIndex;

    private String createdBy;
    @Deprecated
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    @Deprecated
    private String lastEditDate;
    private String lastEditIp;
    private String libType;

    protected Instant createdAt;
    protected Instant updatedAt;

    protected List<String> flowIds;

    @Override
    public boolean equals(Object obj) {
        //比对类型是否一致
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        //比对必要的属性值是否一致
        CompPage pageComp = (CompPage) obj;
        return  Objects.equals(pageCode, pageComp.pageCode)
                && Objects.equals(pageName, pageComp.pageName)
                && Objects.equals(pageDesc, pageComp.pageDesc)
                && Objects.equals(pageInfo, pageComp.pageInfo);
    }
}
