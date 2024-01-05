package com.sunsheen.mom.devops.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Crumb extends BaseModel {

    private String crumbRequestField;
    private String crumb;

}
