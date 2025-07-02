package com.sunsheen.mom.common.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询物质信息参数
 * @author ws
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryRefInfoDto {
    private String projectName;
    private String code;
}
