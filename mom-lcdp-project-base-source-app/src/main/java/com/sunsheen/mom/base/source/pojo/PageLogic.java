package com.sunsheen.mom.base.source.pojo;

import com.sunsheen.mom.base.source.pojo.metadata.PageFlowCompMetadata;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Data
public class PageLogic {
    private String logiId;
    private String logiCode;
    private String logiDesc;
    private String logiName;
    private String logiStorePath;
    private String logiView;
    private String logiInfo;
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
    private String methodName;
    private String graphData;
    private String globalData;
    private String flowArgumentsData;
    private String returnJSON;
    private String judgeIndex;

    private List<PageFlowCompMetadata> compPageFlows;

    @Override
    public boolean equals(Object obj) {
        //比对类型是否一致
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        //比对必要的属性值是否一致
        PageLogic pagelogic = (PageLogic) obj;
        return Objects.equals(logiCode, pagelogic.logiCode)
                && Objects.equals(logiName, pagelogic.logiName)
                && Objects.equals(logiDesc, pagelogic.logiDesc)
                && Objects.equals(version, pagelogic.version);
    }
}
