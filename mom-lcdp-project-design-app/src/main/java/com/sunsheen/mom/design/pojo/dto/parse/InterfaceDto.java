package com.sunsheen.mom.design.pojo.dto.parse;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class InterfaceDto {
    // 1.企业控制域-控制单元特有
    String agreement;
    @JsonProperty("interface")
    String interfaceName;
    // 2.场景单元下特有
    String interfaceDesc;
    String path;
    String protocol;
    // 1、2共有
    String system;
}
