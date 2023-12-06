package com.sunsheen.mom.generate.pojo.dto.source;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 基础资源库-selectObjectLib接口的返回体
 */
@Data
@NoArgsConstructor
public class GetByConditionDto {

    private Integer count;

    private List<ObjectData> funcServList;

    @Data
    public static class ObjectData {
        private String ret;
        private String versionDesc;
        private String code;
        private String lastEditBy;
        private String libType;
        private Map<String, Integer> argsTypeCount;
        private String creationIp;
        private String lastEditDate;
        private String compServices;
        private String creationDate;
        private String version;
        private String isPub;
        private String url;
        private String typeCode;
        private String args;
        private String storePath;
        private String createdBy;
        private String hkdasInfo;
        private String name;
        private String id;
        private String downCnt;
        private String desc;
    }
}
