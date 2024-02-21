package com.sunsheen.mom.generate.pojo.metadata.project;

import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectHistoryMetadata extends BaseProjectMetadata {

    @Schema(description = "历史工程信息")
    private ProjectListVo projectListVo;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ProjectHistoryMetadata))
            return false;
        ProjectHistoryMetadata that = (ProjectHistoryMetadata) o;
        return Objects.equals(super.getProjectName(), that.getProjectName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.getProjectName());
    }
}
