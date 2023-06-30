package com.sunsheen.mom.version.gogs.service;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.MergeResult;
import org.eclipse.jgit.api.MergeResult.MergeStatus;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

import lombok.extern.slf4j.Slf4j;
/**
 * 
 * @author zhengfan
 * @Date 2023年5月
 * @Type GogsCodeServiceImpl
 */
@Service
@Slf4j
public class GogsCodeServiceImpl implements RepositoryCodeService {
	@Autowired
	private GogsProperties gogs;

    @Override
    public Object pull() {
//    	String remoteUrl = gogs.getBaseUrl();
//    	if (CharSequenceUtil.isEmpty(localPath) || CharSequenceUtil.isEmpty(remoteUrl)) {
//    		return null;
//    	}	
//    	try {
//            //System.out.println("执行了----gogs---pull");
//            //实际应为localpath+用户唯一标识+远程地址或localpath+远程地址+用户唯一标识
//            Git git = GogsUtil.getGit(localPath, remoteUrl);
//            
//			git.pull().call();
//		} catch (Exception e) {
//			log.error(e.getMessage(),e);
//		}
    	
        return null;
    }

	@Override
	public Restful pull(String repository) {
		try (Git git = GitUtil.getGit(gogs.getBaseLocalPath()+repository, MiscUtils.getGitRemoteRepositoryUrl(gogs.getBaseUrl(), repository),gogs.getUsername(), gogs.getPassword())) {
			PullResult result = git.pull().call();
			if (result.isSuccessful()) {
				return Restful.builder().code(Restful.CODE_OK).msg("操作成功").build();
			} else {
				// 冲突文件列表
				MergeResult mergeResult = result.getMergeResult();
				if (mergeResult.getMergeStatus() == MergeStatus.CONFLICTING) {
					List<String> conflictFiles = GitUtil.getConflictFiles(git);
					// 将其持久化，redis、数据库等。在add/commit时删除
					
					// 返回冲突详情
					List<DiffEntry> diffEntries = GitUtil.diffHead(git);
					StringBuilder conflictDetails = new StringBuilder();
					for (DiffEntry diffEntry : diffEntries) {
						conflictDetails.append(GitUtil.convertDiffEntry(git, diffEntry)).append("\n");
					}
					return Restful.builder().code(Restful.CODE_ERROR).msg("操作失败，文件冲突").data(conflictDetails).build();
				}
				
			}
			return Restful.builder().code(Restful.CODE_ERROR).msg("操作失败").build();
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(),e);
		}
		
		return Restful.builder().code(Restful.CODE_OK).msg("操作失败，发生异常").build();
	}

	@Override
	public Object pull(String account, String password, String repositoryUrl) {
//		try {
//			Git git = GogsUtil.getGit(getLocalPath(localPath,account,repositoryUrl), repositoryUrl);
//			PullResult result = git.pull().setCredentialsProvider(new UsernamePasswordCredentialsProvider(account, password)).call();
//			if (result.isSuccessful()) {
//				
//			}
//		} catch (Exception e) {
//			log.error(e.getMessage(),e);
//		}
		return "";
	}

	@Override
	public Object push() {
		
		return null;
	}

	@Override
	public Object push(String account, String password, String repositoryUrl) {

		return null;
	}

	@Override
	public Object commit() {
		return null;
	}
    
	/**
	 * 组装储存地址
	 * @param basePath 基地址，配置文件获取
	 * @param account  用户名
	 * @param repositoryUrl 仓库地址
	 * @deprecated(现路径上未加用户名，同时，仓库地址现可直接用仓库名)
 	 * @return
	 */
	@SuppressWarnings("unused")
	@Deprecated
	private String getLocalPath(String basePath, String account, String repositoryUrl) {
		int index = repositoryUrl.lastIndexOf("/");
		
		String repositoryName = index!=-1?repositoryUrl.substring(index+1):"";
		return basePath+File.separator+account+File.separator+repositoryName;
		
	}
  
}
