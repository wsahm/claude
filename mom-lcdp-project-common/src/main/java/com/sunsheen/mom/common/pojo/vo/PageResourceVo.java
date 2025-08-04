package com.sunsheen.mom.common.pojo.vo;

import lombok.Data;
import org.bouncycastle.asn1.bc.ObjectData;

import java.util.List;
import java.util.Map;

@Data
public class PageResourceVo {

    private String id;

    // 场景编码
    private String code;

    // 名称
    private String name;

    // 描述
    private String description;

    // 存储路径
    private String bucket;

    // 文件名
    private String fileName;

    // 版本
    private String version;

    // 图标
    private String icon;

    //所有者的id
    private String creator;

    private Long updateTime;

    private Long createTime;

    private String belong;

    private Map<String, Object> mainBizObject;

    private String uploader;

    private ResourceTreeVo.ResourceType resourceType;

    private ObjectData objectData;

    private List<?> versionList;
}
