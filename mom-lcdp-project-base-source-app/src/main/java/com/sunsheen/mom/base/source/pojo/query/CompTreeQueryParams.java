package com.sunsheen.mom.base.source.pojo.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompTreeQueryParams extends TreeQueryParams {
    private String componentType; // 0:页面渲染，1：页面逻辑流，2：服务装配
}
