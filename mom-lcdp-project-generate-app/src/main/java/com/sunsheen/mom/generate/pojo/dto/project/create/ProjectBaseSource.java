package com.sunsheen.mom.generate.pojo.dto.project.create;

import com.sunsheen.mom.generate.pojo.dto.project.BaseSourceDownload;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectBaseSource extends BaseProject {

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

    @Schema(description = "用户预选的基础资源")
    private List<BaseSourceDownload> baseSourceDtos;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectBaseSource)) return false;
        ProjectBaseSource that = (ProjectBaseSource) o;
        return Objects.equals(super.getProjectName(), that.getProjectName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.getProjectName());
    }
}
