package com.sunsheen.mom.generate.pojo.dto.source;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 基础资源库-selectObjectLib接口的返回体
 */
@Data
@NoArgsConstructor
public class SelectObjectLibDto {

    private Integer count;

    private List<ObjectData> list;

    @Data
    public static class ObjectData {
        private String id;
        private String name;
        private String storPath;
        private String isPub;
        private Integer permCnt;
        private Integer downCnt;
        private String code;
        private String desc;
        private String version;
        private String createdBy;
        private String creationDate;
        private String creationIp;
        private String lastEditBy;
        private String lastEditDate;
        private String lastEditIp;
        private String libType;
    }
}
