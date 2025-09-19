package com.sunsheen.mom.design.pojo.dto.parse;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SystemEquipmentParseDto {
    @JsonProperty("system/device")
    private String systemDevice;
    private String protocol;
    @JsonProperty("interface")
    private String interFace;
    private String description;
}
