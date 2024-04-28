package com.sunsheen.mom.generate.pojo.metadata.object;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ObjectDataMetadata {
    private List<String> role;

    private List<String> data;

    private List<Service> service;

    public ObjectDataMetadata() {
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
