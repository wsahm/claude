package com.sunsheen.mom.generate.pojo.dto.story;

import com.sunsheen.mom.generate.pojo.metadata.project.StoryMetadata;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class StoryDto {

    @Schema(description = "项目名")
    private String projectName;

    @Schema(description = "故事地图内容")
    List<StoryMetadata> stories;
}
