package com.sunsheen.mom.generate.pojo.metadata.object;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
public class FlowDataMetadata {
    private List<String> role;

    private List<String> data;

    private List<Service> service;

    public FlowDataMetadata() {
        role = new ArrayList<>();
        data = new ArrayList<>();
        service = new ArrayList<>();
    }

    @Data
    @AllArgsConstructor
    public static class Service {
        String code;
        String type;
    }
}
