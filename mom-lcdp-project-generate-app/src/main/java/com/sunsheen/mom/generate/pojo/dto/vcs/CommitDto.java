package com.sunsheen.mom.generate.pojo.dto.vcs;

import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import lombok.Data;

import java.util.List;

@Data
public class CommitDto {
    private String projectName;
    private Integer type;
    private String commitMsg;
    private List<ProjectPublishDto> publishDtos;
}
