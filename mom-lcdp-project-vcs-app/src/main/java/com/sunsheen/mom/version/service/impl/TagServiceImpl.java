/**
 * 
 */
package com.sunsheen.mom.version.service.impl;

import java.io.File;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryTagService;
import com.sunsheen.mom.version.properties.ProjectProperties;
import com.sunsheen.mom.version.service.TagService;

/**
 * @author zhengfan
 * @Date 2023年7月12日
 * @Type TagServiceImpl
 */
@Service
public class TagServiceImpl implements TagService {
	@Autowired
	private RepositoryTagService repositoryTagService;

	private final ProjectProperties projectProperties;

	public TagServiceImpl(ProjectProperties projectProperties) {
		this.projectProperties = projectProperties;
	}

	@Override
	public Restful createRelease(String repositoryName, String tagName, String commitId, String tagMessage) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		
		return repositoryTagService.createRelease(projectPath, repositoryName, tagName, commitId, tagMessage);
	}

	@Override
	public Restful deleteRelease(String repositoryName, String tagName) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		
		return repositoryTagService.deleteRelease(projectPath, repositoryName, tagName);
	}

	@Override
	public Restful getReleaseList(String repositoryName) {
		File project = Paths.get(projectProperties.getRootPath(), repositoryName).toFile();
		if (!project.exists()) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
		}
		String projectPath = project.getAbsolutePath();
		
		return repositoryTagService.getReleaseList(projectPath, repositoryName);
	}

}
