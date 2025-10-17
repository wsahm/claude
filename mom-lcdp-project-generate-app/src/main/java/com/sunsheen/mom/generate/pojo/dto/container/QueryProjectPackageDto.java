package com.sunsheen.mom.generate.pojo.dto.container;

import lombok.Data;

@Data
public class QueryProjectPackageDto {
    private String tagName;
    private String repositoryName;
    private String pushTime;
    private String size;
    private String digest;
}
