package com.sunsheen.mom.generate.service.impl.vcs;

import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.exception.BusinessException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitHistoryDto;
import com.sunsheen.mom.generate.pojo.enums.DeployEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;

import cn.hutool.json.JSONUtil;

@Service
public class VcsCodeServiceImpl implements VcsCodeService {
	private static final Logger logger = LoggerFactory.getLogger(VcsCodeServiceImpl.class);
	private final RepositoryCodeService repositoryCodeService;

	private final GlobalProperties globalProperties;

	private final String rootPath;

//	private final ProjectService projectService;

	public VcsCodeServiceImpl(@Qualifier(ProjectConstants.ROOT_PATH) String rootPath,
			@Nullable RepositoryCodeService repositoryCodeService, GlobalProperties globalProperties
//			,ProjectService projectService
	) {
		this.rootPath = rootPath;
		this.repositoryCodeService = repositoryCodeService;
		this.globalProperties = globalProperties;
//		this.projectService = projectService;
	}

	@Override
	public Restful<?> commit(String projectName, String msg, String type) {
		if (type.equals(DeployEnums.BACKEND.getCode())) {
			return commitBackend(projectName, msg);
		} else if (type.equals(DeployEnums.FRONT.getCode())) {
			return commitFront(projectName, msg);
		} else {
			throw new RuntimeException("暂只支持后端代码提交");
		}
	}

	@Override
	public Restful<?> commitAndPush(String projectName, String msg, String type) {
		if (type.equals(DeployEnums.BACKEND.getCode())) {
			return commitAndPushBackend(projectName, msg);
		} else if (type.equals(DeployEnums.FRONT.getCode())) {
			return commitAndPushFront(projectName, msg);
		} else {
			throw new RuntimeException("不支持方式提交");
		}
	}

	@Override
	public Restful<?> push(String projectName, String type) {
		if (type.equals(DeployEnums.BACKEND.getCode())) {
			String backendWork = PathFactory.getProjectWorkPath(rootPath, projectName);
			String backendName = StringFactory.getProjectBackendName(projectName);

			Restful<?> pullRestful = repositoryCodeService.pull(Paths.get(backendWork, backendName).toString(),
					backendName);
			if (Restful.CODE_OK != pullRestful.getCode()) {
				throw new BusinessException(pullRestful.getMsg());
			}
			Restful<?> restful = repositoryCodeService.push(Paths.get(backendWork, backendName).toString(),
					backendName);
			if (restful.getCode() == Restful.CODE_ERROR) {
				throw new BusinessException(restful.getMsg());
			}
			return restful;

		} else {
			throw new RuntimeException("暂只支持后端代码提交");
		}
	}

	@Override
	public Restful push(String projectName, String commitMsg, String account) {
//		long start = System.currentTimeMillis();
//		Restful compileRestful = projectService.compile(projectName);
//		if (compileRestful.getCode() == Restful.CODE_ERROR) {
//			return compileRestful;
//		}
//		if (logger.isDebugEnabled()) {
//			logger.debug("出码耗时：" + (System.currentTimeMillis() - start) + "ms");
//		}
//		String projectPath = Paths.get(globalProperties.getProject().getRootPath(), projectName).toString();
//		String fullMsg = assembleFullMsg(account, commitMsg);
//		Restful<Commit> restful = repositoryCodeService.commitAndPush(projectPath, projectName, fullMsg);
//		if (restful.getCode() == Restful.CODE_ERROR) {
//			return restful;
//		}
//
		return Restful.builder().msg("提交代码成功").build();
	}

	private Restful<?> commitBackend(String projectName, String msg) {
		String backendWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String backendName = StringFactory.getProjectBackendName(projectName);
		Restful<Commit> restful = repositoryCodeService.commit(Paths.get(backendWork, backendName).toString(), "", msg);
		if (restful.getCode() == Restful.CODE_ERROR) {
			throw new BusinessException(restful.getMsg());
		}
		return restful;
	}

	private Restful<?> commitFront(String projectName, String msg) {
		String baseWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);
		long start = System.currentTimeMillis();
		Restful<Commit> restful = repositoryCodeService.commit(Paths.get(baseWork, frontName).toString(), "", msg);
		logger.info("耗时{}ms", System.currentTimeMillis() - start);
		if (restful.getCode() == Restful.CODE_ERROR) {
			throw new BusinessException(restful.getMsg());
		}
		return restful;
	}

	private Restful<?> commitAndPushFront(String projectName, String msg) {
		String baseWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String frontName = StringFactory.getProjectFrontName(projectName);

		Restful<Commit> commitRestful = repositoryCodeService.commit(Paths.get(baseWork, frontName).toString(), "",
				msg);
		if (commitRestful.getCode() == Restful.CODE_ERROR) {
			throw new BusinessException(commitRestful.getMsg());
		}

        Restful<?> pullRestful = repositoryCodeService.pull(Paths.get(baseWork, frontName).toString(), frontName);
        if (Restful.CODE_OK != pullRestful.getCode()) {
            throw new BusinessException(pullRestful.getMsg());
        }

		Restful<?> pushRestful = repositoryCodeService.push(Paths.get(baseWork, frontName).toString(), frontName);
		if (pushRestful.getCode() == Restful.CODE_ERROR) {
			throw new BusinessException(pushRestful.getMsg());
		}
		return pushRestful;
	}

	private Restful<?> commitAndPushBackend(String projectName, String msg) {
		String backendWork = PathFactory.getProjectWorkPath(rootPath, projectName);
		String backendName = StringFactory.getProjectBackendName(projectName);

		Restful<Commit> commitRestful = repositoryCodeService.commit(Paths.get(backendWork, backendName).toString(), "",
				msg);
		if (commitRestful.getCode() == Restful.CODE_ERROR) {
			throw new BusinessException(commitRestful.getMsg());
		}

        Restful<?> pullRestful = repositoryCodeService.pull(Paths.get(backendWork, backendName).toString(),
                backendName);
        if (Restful.CODE_OK != pullRestful.getCode()) {
            throw new BusinessException(pullRestful.getMsg());
        }

		Restful<?> pushRestful = repositoryCodeService.push(Paths.get(backendWork, backendName).toString(),
				backendName);
		if (pushRestful.getCode() == Restful.CODE_ERROR) {
			throw new BusinessException(pushRestful.getMsg());
		}
		return pushRestful;
	}

	/**
	 * @param account
	 * @return
	 */
	private String assembleFullMsg(String account, String commitMsg) {
		CommitHistoryDto commitHistoryDto = new CommitHistoryDto();
		commitHistoryDto.getAuthor().setAccount(account);
		commitHistoryDto.setCommitMsg(commitMsg);

		return JSONUtil.toJsonStr(commitHistoryDto);
	}
}
