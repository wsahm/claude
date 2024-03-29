package com.sunsheen.mom.generate.pojo.metadata.project;

import lombok.Data;

import java.util.List;

@Data
public class StoryMetadata {

    private String name;
    private String code;
    private Integer col;
    private String manger_name;
    private String manager_pic;
    private String description;
    private List<Object> appendix;
    private List<Knowledge> knowledge;
    private List<Object> relation;
    private List<Story> story;

    @Data
    public static class Knowledge {
        private String name;
    }

    @Data
    public static class Story {
        private String description;
    }
}
