package com.sunsheen.mom.generate.pojo.dto.gateway;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddRouteDto {
    private String method = "ALL";
    /**
     * 映射地址
     */
    private String destination;
    /**
     * 应用编码
     */
    private String appCode;
    /**
     * 转发前缀
     */
    private String restPrefix;
    /**
     * 网关应用编码
     */
    private String gatewayAppId;
    /**
     * 描述
     */
    private String description;
    private String pid = "";
}
