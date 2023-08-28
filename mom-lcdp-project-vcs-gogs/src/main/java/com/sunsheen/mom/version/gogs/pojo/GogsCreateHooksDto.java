package com.sunsheen.mom.version.gogs.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GogsCreateHooksDto {

    private String id;

    private String type;

    private boolean active;

    private Config config;

    private List<String> events;

    @JsonProperty("updated_at")
    private Date updatedAt;

    @JsonProperty("created_at")
    private Date createdAt;

    @Data
    public static class Config {

        private String url;

        @JsonProperty("content_type")
        private String contentType;
    }
}
