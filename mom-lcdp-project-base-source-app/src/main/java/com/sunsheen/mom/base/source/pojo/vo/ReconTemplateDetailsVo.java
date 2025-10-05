package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.entity.Industry;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReconTemplateDetailsVo {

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

    //类型
    private ResourceType resourceType;

    // 版本
    private String version;

    // 图标
    private String icon;

    //所有者的id
    private String creator;

    private Long updateTime;

    private Long createTime;

    private Industry industry;

    private String belong;

    private Map<String, Object> mainBizObject;

    private String uploader;

    /**
     * 外部服务构件数量
     */
    private Long serviceCompCount;
    /**
     * 通用构件数量
     */
    private Long generalCompCount;

}
