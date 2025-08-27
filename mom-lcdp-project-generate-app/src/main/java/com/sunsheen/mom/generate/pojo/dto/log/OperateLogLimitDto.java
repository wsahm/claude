package com.sunsheen.mom.generate.pojo.dto.log;

import com.sunsheen.mom.common.pojo.dto.BaseLimitDto;
import lombok.Data;

@Data
public class OperateLogLimitDto extends BaseLimitDto {
    private String projectName;
    private String code;
    private String operator;
    private String ip;
    private String resourceType;
    private String type;
}
