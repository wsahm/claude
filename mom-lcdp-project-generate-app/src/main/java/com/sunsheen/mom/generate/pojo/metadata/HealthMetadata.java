package com.sunsheen.mom.generate.pojo.metadata;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HealthMetadata {

    private String code;

    private String name;

    @Builder.Default
    private boolean health = true;
}
