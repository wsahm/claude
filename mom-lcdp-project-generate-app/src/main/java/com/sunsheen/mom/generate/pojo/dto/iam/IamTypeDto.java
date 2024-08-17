package com.sunsheen.mom.generate.pojo.dto.iam;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IamTypeDto {

    private String id;

    private String name;

    private String code;

    private String type;
}
