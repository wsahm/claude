/**
 *
 */
package com.sunsheen.mom.generate.strategy.impl.project;

import java.nio.file.Paths;

import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateHistoryDto;
import com.sunsheen.mom.generate.pojo.vo.ProjectListVo;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.CreateProjectStrategy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年11月14日
 */

@Service("history")
public class HistoryProjectCreateStrategy implements CreateProjectStrategy {

	private final GlobalProperties globalProperties;
	private final String rootPath;

	public HistoryProjectCreateStrategy(GlobalProperties globalProperties) {
		this.globalProperties = globalProperties;
		this.rootPath = globalProperties.getProject().getRootPath();
	}

	@Override
	public Restful createProject(ProjectCreateHistoryDto projectCreateHistoryDto) {
		String sourceType = projectCreateHistoryDto.getProjectListVo().getSourceType();

		if (ProjectListVo.SOURCE_TYPE_GOGS.equals(sourceType)) {
			// 从git上拉取
			// 更改名称
			// 调用oml构建
			return createProjectByGogs(projectCreateHistoryDto);
		}
		return createProjectByLocal(projectCreateHistoryDto);
	}

	private Restful createProjectByGogs(ProjectCreateHistoryDto projectCreateHistoryDto) {
		return null;

	}

	private Restful createProjectByLocal(ProjectCreateHistoryDto projectCreateHistoryDto) {
		ProjectListVo projectListVo = projectCreateHistoryDto.getProjectListVo();
		
		String oldProjectName = projectListVo.getProjectName();
		String newProjectName = projectCreateHistoryDto.getProjectName();
		FileUtil.copy(Paths.get(rootPath, oldProjectName).toFile(), Paths.get(rootPath, newProjectName).toFile(), true);
		String oldProjectString = FileUtil.readUtf8String(Paths.get(rootPath, oldProjectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT).toFile());
		ProjectCreateDto oldProjectCreateDto = JSONUtil.toBean(oldProjectString, ProjectCreateDto.class);
		ProjectCreateDto projectCreateDto = assembleProjectCreateDto(oldProjectCreateDto,projectCreateHistoryDto);
		// 修改新项目的.project文件
		CreateProjectUtil.writeDotProject(rootPath, projectCreateDto);
		// 还没有删除.git，重新生成哪些文件
		return null;

	}

	/**
	 * @param projectCreateHistoryDto
	 * @return
	 */
	private ProjectCreateDto assembleProjectCreateDto(ProjectCreateDto oldProjectCreateDto ,ProjectCreateHistoryDto projectCreateHistoryDto) {
		ProjectCreateDto projectCreateDto = BeanUtil.copyProperties(projectCreateHistoryDto, ProjectCreateDto.class);
		projectCreateDto.setBaseSourceDtos(oldProjectCreateDto.getBaseSourceDtos());
		return projectCreateDto;
	}
}
