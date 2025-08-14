package com.sunsheen.mom.base.source.pojo.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResourceKeywordDto {
    private String id;
    private String keyword;
    private String resourceId;
}
