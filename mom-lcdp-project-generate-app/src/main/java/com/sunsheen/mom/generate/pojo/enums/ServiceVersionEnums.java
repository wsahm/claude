package com.sunsheen.mom.generate.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ServiceVersionEnums {
    V3("0.3", "v0.3", "hearken.datasource", "default"),
    V4("0.4", "v0.4", "hearken.database", "default");

    private final String version;
    private final String name;
    private final String ymlConfigPath;
    private final String defaultConfigName;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ServiceVersionEnums fromCode(String version) {
        return Arrays.stream(ServiceVersionEnums.values())
                .filter(e -> e.version.equalsIgnoreCase(version))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的版本：" + version));
    }

    @JsonValue
    public String getCode() {
        return version;
    }
}
