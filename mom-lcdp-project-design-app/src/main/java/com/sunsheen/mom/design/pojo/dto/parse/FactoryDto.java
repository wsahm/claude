package com.sunsheen.mom.design.pojo.dto.parse;

import lombok.Data;

import java.util.List;

@Data
public class FactoryDto {
    private String name;
    private String code;
    private String description;
    private String physicalModel;
    private List<BusinessProcessDto> businessProcesses;
    private List<BusinessAreaDto> businessAreas;
    private List<RoleRefDto> roles;
    private List<DeviceDto> devices;
    private List<ProductLineDto> productLines;
    private List<RegionDto> regions;
    private List<StorageDto> storages;
}
