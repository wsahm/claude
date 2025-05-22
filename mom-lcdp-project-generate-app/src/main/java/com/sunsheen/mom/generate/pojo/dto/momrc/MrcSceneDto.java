package com.sunsheen.mom.generate.pojo.dto.momrc;

import com.sunsheen.mom.generate.pojo.enums.MrcSceneTypeEnums;
import lombok.Data;

import java.util.List;

@Data
public class MrcSceneDto {
    private Long id;
    private Long pid;
    private String name;
    private MrcSceneTypeEnums type;
    private Integer seq;
    private List<MrcSceneDto> children;
}
