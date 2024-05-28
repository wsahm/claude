package com.sunsheen.mom.base.source.pojo.entity;

import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.enums.FileEndEnum;
import com.sunsheen.mom.base.source.pojo.enums.FileSuffixEnum;
import com.sunsheen.mom.common.pojo.metadata.SceneMetadata;
import io.micrometer.common.util.StringUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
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
    /**
     * 用{@code createdAt}替代
     */
    @Deprecated(forRemoval = true)
    private String creationDate;
    private String creationIp;
    private String lastEditBy;
    /**
     * 用{@code updatedAt}替代
     */
    @Deprecated(forRemoval = true)
    private String lastEditDate;
    private String lastEditIp;
    private String libType;
    private Instant createdAt;
    private Instant updatedAt;
    // 角色
    private List<String> objectRoles;
    // 数据对象
    private List<String> objectData;
    // 服务
    private List<String> objectServices;

    @Override
    public boolean equals(Object obj) {
        //比对类型是否一致
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        //比对必要的属性值是否一致
        Scene scene = (Scene) obj;
//        System.out.println(scenId == scene.scenId);
        return Objects.equals(scenName, scene.scenName)
                && Objects.equals(scenCode, scene.scenCode)
                && Objects.equals(scenDesc, scene.scenDesc)
                && Objects.equals(version, scene.version);
    }

    public Scene(SceneMetadata baseMetadata) {
        setScenName(baseMetadata.getMeta().getName());
        setScenCode(baseMetadata.getMeta().getCode());
        setScenDesc(baseMetadata.getMeta().getDescribe());
        setVersion(
                StringUtils.isNotEmpty(baseMetadata.getMeta().getVersion()) ? baseMetadata.getMeta().getVersion()
                        : BaseSourceConstants.INIT_VERSION);
        setScenId(baseMetadata.getMeta().getCode());
        setScenStorPath(baseMetadata.getMeta().getCode() + "/" + baseMetadata.getMeta().getCode()
                + FileSuffixEnum.SCENE + FileEndEnum.INFO);
        setParScenId(baseMetadata.getReference().getBelong());
        setPreScenId(baseMetadata.getReference().getPreScene());
        setDomnId(baseMetadata.getReference().getBelongSubDomain());
        setCreatedBy(baseMetadata.getMeta().getCreator());
        if (baseMetadata.getMeta().getCreateTime() != 0) {
            setCreationDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getCreateTime())));
        }
        if (baseMetadata.getMeta().getUpdateTime() != 0) {
            setLastEditDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .format(new Date(baseMetadata.getMeta().getUpdateTime())));
        }
    }

//    public void setObjectData(List<String> objectData) {
//        this.objectData = JSONUtil.toJsonStr(objectData);
//    }
//
//    public List<String> getObjectData() {
//        return JSONUtil.toList(objectData, String.class);
//    }
//
//    public void setObjectServices(List<String> objectServices) {
//        this.objectServices = JSONUtil.toJsonStr(objectServices);
//    }
//
//    public List<String> getObjectServices() {
//        return JSONUtil.toList(objectServices, String.class);
//    }
//
//    public void setObjectRoles(List<String> objectRoles) {
//        this.objectRoles = JSONUtil.toJsonStr(objectRoles);
//    }
//
//    public List<String> getObjectRoles() {
//        return JSONUtil.toList(objectRoles, String.class);
//    }
}
