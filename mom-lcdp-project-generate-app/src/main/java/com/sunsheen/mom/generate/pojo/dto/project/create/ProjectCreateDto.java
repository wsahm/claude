package com.sunsheen.mom.generate.pojo.dto.project.create;

import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class ProjectCreateDto extends BaseProjectMetadata {

//    @Schema(description = "用户预选的基础资源")
//    private List<BaseSourceDownload> baseSourceDtos;
    
//    @Schema(description = "历史工程信息")
//    private ProjectListVo projectListVo;

//    @Schema(description = "项目类型")
//    private String type;

    @Schema(description = "工程部署节点id")
    private String deployNodes;
}
