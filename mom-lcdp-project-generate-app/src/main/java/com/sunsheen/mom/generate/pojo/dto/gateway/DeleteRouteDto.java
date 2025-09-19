package com.sunsheen.mom.generate.pojo.dto.gateway;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteRouteDto {
    private String routeId;
    private String gatewayId;
}
