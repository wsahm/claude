package com.sunsheen.mom.generate.pojo.dto.view;

import lombok.Data;

import java.util.List;

@Data
public class TreeViewDto extends ViewBaseDto {

    private String code;

    private String name;

    List<TreeViewDto> children;
}
