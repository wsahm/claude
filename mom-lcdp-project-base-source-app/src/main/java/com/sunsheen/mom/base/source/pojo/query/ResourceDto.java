package com.sunsheen.mom.base.source.pojo.query;

import com.sunsheen.mom.base.source.pojo.entity.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResourceDto {
    private String id;
    private String code;
    private String name;
    private String bucket;
    private ResourceType resourceType;
    private String version;
    private String enabled;
}
