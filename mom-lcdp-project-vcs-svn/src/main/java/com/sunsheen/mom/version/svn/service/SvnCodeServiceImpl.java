package com.sunsheen.mom.version.svn.service;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.svn.constants.SvnConstants;
import com.sunsheen.mom.version.svn.properties.SvnProperties;
import com.sunsheen.mom.version.svn.utils.SvnUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.tmatesoft.svn.core.SVNCommitInfo;
import org.tmatesoft.svn.core.SVNErrorMessage;
import org.tmatesoft.svn.core.SVNException;
import org.tmatesoft.svn.core.wc.SVNRevision;
import org.tmatesoft.svn.core.wc.SVNStatus;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * @author zhengfan
 * @Date 2023年7月
 * @Type SvnCodeServiceImpl
 */
@Service("svn代码操作")
@Slf4j
public class SvnCodeServiceImpl implements RepositoryCodeService {
    private final String username;
    private final String password;
    private final SvnProperties svnProperties;

    public SvnCodeServiceImpl(SvnProperties svnProperties) {
        this.svnProperties = svnProperties;
        this.username = svnProperties.getUsername();
        this.password = svnProperties.getPassword();
    }

    @Override
    public Restful pull(String projectPath, String repository) {
        String url = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + SvnConstants.TRUNK;
        // String localPath = svnProperties.getBaseLocalPath() + account +
        // File.separator + repository;
        try {
            long revision = SvnUtil.checkout(url, projectPath, username, password);

            return Restful.builder().msg("拉取代码成功").data(revision).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("拉取代码失败").build();
        }
    }
    
    

    @Override
	public Restful<Commit> commit(String projectPath, String repositoryName, String commitMsg) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
    public Restful commitAndPush(String projectPath, String repository, String commitMsg) {
        // String localPath = svnProperties.getBaseLocalPath() + account +
        // File.separator + repository;
        try {
            SvnUtil.add(projectPath);
            SVNCommitInfo commitInfo = SvnUtil.commit(projectPath, commitMsg, username, password);
            SVNErrorMessage errorMessage = commitInfo.getErrorMessage();
            if (errorMessage == null) {
                return Restful.builder().code(Restful.CODE_OK).msg("推送成功").build();
            }
            return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败" + errorMessage.getMessage()).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("推送失败，发生异常").build();
        }
    }

    @Override
    public Restful<Commit> push(String projectPath, String repositoryName, String commitMsg, List<String> filePaths) {
        return null;
    }

    @Override
    public Restful clone(String rootPath, String repository, boolean isForce) {
        String projectPath = Paths.get(rootPath, repository).toString();
        String url = svnProperties.getBaseUrl() + repository + SvnConstants.SEPERATOR + SvnConstants.TRUNK;
        try {
            long revision = SvnUtil.checkout(url, projectPath, username, password);

            return Restful.builder().msg("克隆代码成功").data(revision).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.builder().code(Restful.CODE_ERROR).msg("克隆代码失败").build();
        }
    }

    @Override
    public Restful<List<String>> getConflictFiles(String projectPath, String repository) {
        try {
            List<SVNStatus> svnStatusList = SvnUtil.status(projectPath, username, password);
            Set<String> confilictFiles = new LinkedHashSet<>();
            for (SVNStatus svnStatus : svnStatusList) {
                // 冲突则添加
                if (svnStatus.isConflicted()) {
                    confilictFiles.add(svnStatus.getFile().getAbsolutePath());
                }
            }
            return Restful.<List<String>>builder().data(new ArrayList<>(confilictFiles)).build();
        } catch (SVNException e) {
            log.error(e.getMessage(), e);
            return Restful.<List<String>>builder().code(Restful.CODE_ERROR).msg("获取冲突列表失败，发生异常").build();
        }
    }

    @Override
    public Restful<String> getConflictInfo(String projectPath, String repositoryName, List<Object> conflictList) {
        StringBuilder conflictDetails = new StringBuilder();
        for (Object conflictItem : conflictList) {
            try {
                String details = SvnUtil.diff(FileUtil.file(conflictItem.toString()), SVNRevision.HEAD,
                        SVNRevision.WORKING, username, password);
                conflictDetails.append(details).append("\n");
            } catch (SVNException | IOException e) {
                log.error(e.getMessage(), e);
                return Restful.<String>builder().code(Restful.CODE_ERROR).msg("获取冲突信息失败，发生异常").build();
            }

        }
        return Restful.<String>builder().code(Restful.CODE_OK).data(conflictDetails.toString()).msg("获取冲突内容成功").build();
    }

    @Override
    public Restful<String> diffHead(String projectPath, String repositoryName, String conflictPath) {
        if (!FileUtil.exist(conflictPath)) {
            return Restful.<String>builder().code(Restful.CODE_ERROR).msg(conflictPath + "该路径下没有文件").build();
        }

        try {
            String details = SvnUtil.diff(FileUtil.file(conflictPath), SVNRevision.HEAD, SVNRevision.WORKING, username,
                    password);
            return Restful.<String>builder().code(Restful.CODE_OK).data(details).msg("获取冲突内容成功").build();
        } catch (SVNException | IOException e) {
            log.error(e.getMessage(), e);
            return Restful.<String>builder().code(Restful.CODE_ERROR).msg("获取冲突内容失败，发生异常").build();
        }
    }
}
