package com.sunsheen.mom.generate.pojo.metadata.project;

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
public class ProjectBaseSourceMetadata extends BaseProjectMetadata {

	@Schema(description = "用户预选的基础资源")
	private List<BaseSourceDownload> baseSourceDtos;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof ProjectBaseSourceMetadata)) {
			return false;
		}
		ProjectBaseSourceMetadata that = (ProjectBaseSourceMetadata) o;
		return Objects.equals(super.getProjectName(), that.getProjectName());
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.getProjectName());
	}
}
