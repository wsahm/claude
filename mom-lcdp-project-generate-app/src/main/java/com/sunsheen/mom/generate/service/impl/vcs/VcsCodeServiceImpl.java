package com.sunsheen.mom.generate.service.impl.vcs;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.service.vcs.VcsCodeService;
import com.sunsheen.mom.generate.service.vcs.VcsLogService;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

@Service
public class VcsCodeServiceImpl implements VcsCodeService {
	private final RepositoryCodeService repositoryCodeService;

	private final DevopsService devopsService;

	private final GlobalProperties globalProperties;

	private final VcsLogService vcsLogService;

	public VcsCodeServiceImpl(RepositoryCodeService repositoryCodeService, GlobalProperties globalProperties,
			DevopsService devopsService, VcsLogService vcsLogService) {
		this.repositoryCodeService = repositoryCodeService;
		this.globalProperties = globalProperties;
		this.devopsService = devopsService;
		this.vcsLogService = vcsLogService;
	}

	@Override
	public Restful push(String projectName, String commitMsg, String token) {
		Restful r1 = devopsService.devopsState(projectName);
		if (r1.getCode() == Restful.CODE_ERROR) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("上一次发布还未完成").build();
		}

		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
		Restful<Commit> restful = repositoryCodeService.push(projectPath, projectName, commitMsg);
		if (restful.getCode() == Restful.CODE_ERROR) {
			return Restful.builder().code(Restful.CODE_ERROR).msg("推送代码失败").build();
		}
		// 增加日志
		vcsLogService.addCommit(projectPath, projectName, token, restful.getData());

		return devopsService.addSignal(projectName);
	}
}
