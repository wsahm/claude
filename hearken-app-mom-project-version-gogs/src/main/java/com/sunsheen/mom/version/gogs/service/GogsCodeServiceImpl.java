package com.sunsheen.mom.version.gogs.service;

import java.io.File;
import java.io.IOException;

import com.sunsheen.mom.common.pojo.Restful;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.stereotype.Service;

import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import com.sunsheen.mom.version.gogs.properties.GogsProperties;
import com.sunsheen.mom.version.gogs.utils.GogsUtil;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class GogsCodeServiceImpl implements RepositoryCodeService {
	
	private GogsProperties gogs;
	private final String localPath;

	public GogsCodeServiceImpl(GogsProperties gogsProperties) {
		gogs = gogsProperties;
		localPath = gogs.getLocal();
	}
	
    @Override
    public Object pull() {
    	String remoteUrl = gogs.getRemote();
    	if (CharSequenceUtil.isEmpty(localPath) || CharSequenceUtil.isEmpty(remoteUrl)) {
    		return null;
    	}	
    	try {
            //System.out.println("执行了----gogs---pull");
            //实际应为localpath+用户唯一标识+远程地址或localpath+远程地址+用户唯一标识
            Git git = GogsUtil.getGit(localPath, remoteUrl);
            
			git.pull().call();
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
    	
        return null;
    }

	@Override
	public Restful pull(String repository) {
		return null;
	}

	@Override
	public Object pull(String account, String password, String repositoryUrl) {
		try {
			Git git = GogsUtil.getGit(getLocalPath(localPath,account,repositoryUrl), repositoryUrl);
			PullResult result = git.pull().setCredentialsProvider(new UsernamePasswordCredentialsProvider(account, password)).call();
			if (result.isSuccessful()) {
				
			}
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
		return "";
	}

	@Override
	public Object push() {
		return null;
	}

	@Override
	public Object push(String account, String password, String repositoryUrl) {
		try {
			Git git = GogsUtil.getGit(getLocalPath(localPath,account,repositoryUrl), repositoryUrl);
			git.push().setCredentialsProvider(new UsernamePasswordCredentialsProvider(account, password)).call();
		
		} catch (IOException | GitAPIException e) {
			log.error(e.getMessage(),e);
		}
		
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
 	 * @return
	 */
	private String getLocalPath(String basePath, String account, String repositoryUrl) {
		int index = repositoryUrl.lastIndexOf("/");
		
		String repositoryName = index!=-1?repositoryUrl.substring(index+1):"";
		return basePath+File.separator+account+File.separator+repositoryName;
		
	}
  
}
