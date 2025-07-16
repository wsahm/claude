package com.sunsheen.mom.base.source.pojo.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class  ReferenceIdProjection {
    private String id;
    private String resourceId;
    private String parentId;
}