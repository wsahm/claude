package com.sunsheen.mom.base.source.pojo.vo;

import com.sunsheen.mom.base.source.pojo.dto.IamAccountDto;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.common.pojo.metadata.object.ObjectDataMetadata;
import lombok.Data;

import java.util.List;

@Data
public class ResourceInfoVo {

    private Resource resource;

    private ObjectDataMetadata objectDataMetadata;

    private List<ResourceInfoVo> children;

    private IamAccountDto creator;

    private List<Resource> parent;
}
