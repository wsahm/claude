package com.sunsheen.mom.generate.pojo.metadata.object;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FlowDataMetadata {
    private List<String> role;

    private List<String> data;

    private List<Service> Service;

    public FlowDataMetadata() {
        role = new ArrayList<>();
        data = new ArrayList<>();
        Service = new ArrayList<>();
    }

    @Data
    @AllArgsConstructor
    public static class Service {
        String code;
        String type;
    }
}
