package com.sunsheen.mom.base.source.pojo.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor@AllArgsConstructor
public class QueryReferenceDto {
    private String id;
    private ResourceDto resource;
    private ResourceDto parent;
}
