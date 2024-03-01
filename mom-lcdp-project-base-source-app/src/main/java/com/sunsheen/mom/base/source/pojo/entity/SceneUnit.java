package com.sunsheen.mom.base.source.pojo.entity;

import lombok.Data;

import java.util.Objects;

@Data
public class SceneUnit {
    private String unitId;
    private String scenId;
    private PrimaryObj primaryObj;
    private String primaryPageId;
    private String unitName;
    private String unitCode;
    private String unitDesc;

    /*****可视化工具生成的字段*****/
    private String unitContent;
    private String unitTree;
    private String i18n;
    /*****列表统计的个数*****/
    //关联对象个数
    private int objCnt;
    //关联页面个数
    private int pageCnt;
    //关联页面逻辑流个数
    private int logicCnt;
    //是否启用
    private String isPub;

    private String unitStorPath;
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
        SceneUnit scene = (SceneUnit) obj;
        return Objects.equals(unitCode, scene.unitCode)
                && Objects.equals(unitContent, scene.unitContent)
                && Objects.equals(unitTree, scene.unitTree)
                && Objects.equals(i18n, scene.i18n);
    }
}
