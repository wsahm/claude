package com.sunsheen.mom.base.source.pojo;

import com.sunsheen.mom.base.source.pojo.metadata.PageCompMetadata;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Data
public class Page {
    private String pageId;
    private String pageCode;
    private String pageDesc;
    private String pageName;
    private String pageStorePath;
    private String pageInfo;
    private String version;
    private String versionDesc;
    private String isPub;
    private String createdBy;
    @Deprecated
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    @Deprecated
    private String lastEditDate;
    private String lastEditIp;

    protected Instant createdAt;
    protected Instant updatedAt;
    /*******上传字段*******/
    private String componentsMap;
    private String componentsTree;
    private String i18n;

//    private List<PageCompMetadata> compPages;

    private List<com.sunsheen.mom.common.pojo.metadata.component.PageCompMetadata> compPages;

    @Override
    public boolean equals(Object obj) {
        //比对类型是否一致
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        //比对必要的属性值是否一致
        Page page = (Page) obj;
        return Objects.equals(pageCode, page.pageCode)
                && Objects.equals(pageName, page.pageName)
                && Objects.equals(pageDesc, page.pageDesc)
                && Objects.equals(version, page.version);
    }
}
