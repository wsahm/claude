package com.sunsheen.mom.generate.pojo.dto.project;

import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectCreateHistoryDto extends BaseProjectCreateDto {

//    @Schema(description = "项目名称-英文名称")
//    private String projectName;
//
//    @Schema(description = "项目名称-汉语名称")
//    private String projectAsName;
//
//    @Schema(description = "图标存放的文件地址")
//    private String icon;
//
//    @Schema(description = "工程模式")
//    private String projectMode;
//
//    @Schema(description = "领域")
//    private String domain;
//
//    @Schema(description = "描述")
//    private String description;
//
//    @Schema(description = "关联用户信息")
//    private String creator;
//
//    @Schema(description = "创建时间-时间戳")
//    private Long createTime;
//
//    @Schema(description = "更新时间-时间戳")
//    private Long updateTime;

    @Schema(description = "历史工程信息")
    private ProjectListVo projectListVo;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ProjectCreateHistoryDto))
            return false;
        ProjectCreateHistoryDto that = (ProjectCreateHistoryDto) o;
        return Objects.equals(super.getProjectName(), that.getProjectName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.getProjectName());
    }
}
