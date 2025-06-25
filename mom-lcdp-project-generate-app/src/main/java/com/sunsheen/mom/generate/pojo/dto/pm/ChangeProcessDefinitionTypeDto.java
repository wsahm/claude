package com.sunsheen.mom.generate.pojo.dto.pm;

import lombok.Data;

@Data
public class ChangeProcessDefinitionTypeDto {
    private String defId;
    private String typeId;
    private String typeName;
}
