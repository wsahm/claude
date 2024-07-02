package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.dto.IamAccountDto;
import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import lombok.Data;

@Data
public class ResourceReviewVo {

    private String id;

    private String fileName;

    private String name;

    private ResourceType type;

    private String bucket;

    private String state;

    private IamAccountDto creator;

    private IamAccountDto approver;

    private Long approveTime;

    private Long createTime;

    private Long updateTime;
}
