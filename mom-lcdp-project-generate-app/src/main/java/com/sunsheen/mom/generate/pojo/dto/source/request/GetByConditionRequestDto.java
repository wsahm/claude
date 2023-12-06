package com.sunsheen.mom.generate.pojo.dto.source.request;

import lombok.Data;

@Data
public class GetByConditionRequestDto {

    private String name;
    private String code;
    private String isPub;
    private String typeCode;
    private Boolean isAsc;
    private String sortBy;
    private Integer pageIndex;
    private Integer pageSize;

    public GetByConditionRequestDto() {
        this.name = null;
        this.code = null;
        this.isPub = null;
        this.typeCode = null;
        this.isAsc = null;
        this.sortBy = null;
        this.pageIndex = null;
        this.pageSize = null;
    }
}
