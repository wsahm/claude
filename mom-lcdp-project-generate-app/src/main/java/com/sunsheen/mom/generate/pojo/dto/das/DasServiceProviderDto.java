package com.sunsheen.mom.generate.pojo.dto.das;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DasServiceProviderDto {

    private String appId;

    private String appName;

    private String appCode;

    private String ip;

    private Integer port;

    private List<DasServiceProviderDto.ApiInfo> rest;

    private List<DasServiceProviderDto.ApiInfo> websocket;

    private List<DasServiceProviderDto.ApiInfo> rpc;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ApiInfo {
        private String id;

        private String name;

        private String interfaceName;

        private String descrip;

        private String version;

        private String status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DasServiceProviderDto that)) return false;
        return Objects.equals(appCode, that.appCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(appCode);
    }
}
