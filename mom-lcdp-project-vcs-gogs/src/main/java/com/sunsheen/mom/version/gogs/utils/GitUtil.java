/**
 * 
 */
package com.sunsheen.mom.version.gogs.utils;

import java.io.File;
import java.io.IOException;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年5月30日
 * @Type GogsUtil
 * git操作工具类，通用，支持多种git
 */
public class GitUtil {
	private GitUtil() {
		throw new IllegalArgumentException("该类不能被实例化");
	}
	/**
	 * 获取Git
	 * @param localProjectPath 本地路径
	 * @return
	 * @throws IOException
	 * @throws GitAPIException
	 */
	public static Git getGit (String localProjectPath) throws IOException, GitAPIException {
        return getGit(localProjectPath, null);   
    }
	/**
	 * 获取Git
	 * @param localPath
	 * @param remoteUrl
	 * @return
	 * @throws IOException
	 * @throws GitAPIException
	 */
	public static Git getGit (String localPath, String remoteUrl) throws IOException, GitAPIException {
        return getGit(localPath, remoteUrl, null, null); 
    }
	/**
	 * 获取Git
	 * @param localPath
	 * @param remoteUrl
	 * @param username
	 * @param password
	 * @return
	 * @throws IOException
	 * @throws GitAPIException
	 */
	public static Git getGit(String localPath, String remoteUrl, String username, String password) throws IOException, GitAPIException {
        String separator = File.separator;
        File parentFile = FileUtil.mkdir(localPath);
        File gitDir = new File(localPath+separator+Constants.DOT_GIT_EXT);
        // 本地不存在.git目录 init.git目录
        if (!gitDir.exists()){
            Git.init().setDirectory(parentFile).call();
            // 不存在才设置config信息，节省性能
            storeConfig(gitDir,remoteUrl,username, password);
        }
        
        return Git.open(gitDir);   
    }

	/**
	 * 设置git config文件信息
	 * @param gitDir git目录
	 * @param remoteUrl 远程地址
	 * @param username 用户名
	 * @param password 密码
	 * @throws IOException
	 */
	private static void storeConfig(File gitDir, String remoteUrl, String username, String password) throws IOException {
		if (gitDir == null || !gitDir.exists()) {
			return ;
		}
		Repository repository = new FileRepositoryBuilder().setGitDir(gitDir).build();
    	StoredConfig config = repository.getConfig();
    	// 指定凭据助手为默认方式，不指定也可，因为是默认，明文存储在配置文件
    	config.setString("credential", null, "helper", "store");
    	if (CharSequenceUtil.isNotEmpty(remoteUrl)) {
    		config.setString("remote", "origin", "url", remoteUrl);
		}
    	// fetch时，从source拉取到destination
        config.setString("remote", "origin", "fetch", "+refs/heads/*:refs/remotes/origin/*");
        // 此行代码表示branch配置项下，本地master分支下有一个名为origin的远程仓库，
        // 若remote并未显式定义，则直接使用git bash时，git push（不加任何其他参数，就会读取配置文件内容）会报错
        // 在使用api操作git时，默认remote名为origin，除非使用setRemote修改remote值
        config.setString("branch", "master", "remote", Constants.DEFAULT_REMOTE_NAME);
        config.setString("branch", "master", "merge", "refs/heads/master");
        if (CharSequenceUtil.isNotEmpty(username) && CharSequenceUtil.isNotEmpty(password)) {
        	config.setString("user", null, "name", username);
            config.setString("user", null, "user", username);
            config.setString("user", null, "password", password);
		}
        
		config.save();
	}
	/**
	 * 创建本地分支
	 * @param git
	 * @param branchName
	 * @throws GitAPIException
	 */
	public static void createLocalBranch(Git git,String branchName) throws GitAPIException {
		createLocalBranch(git, branchName, false);
	}
	/**
	 * 创建本地分支
	 * @param git
	 * @param branchName
	 * @param isForce 是否强行创建
	 * @throws GitAPIException
	 */
	public static void createLocalBranch(Git git,String branchName,boolean isForce) throws GitAPIException {
		git.branchCreate().setName(branchName).setForce(isForce).call();
	}
	
	/**
	 * 创建远程分支
	 * @param git
	 * @param branchName
	 * @param username
	 * @param password
	 * @return
	 * @throws GitAPIException
	 */
	public static Iterable<PushResult> createRemoteBranch(Git git, String branchName,String username, String password) throws GitAPIException {
		return createRemoteBranch(git, null, branchName, username, password);	
	}
	
	/**
	 * 创建远程分支
	 * @param git
	 * @param localBranch
	 * @param branchName
	 * @param username
	 * @param password
	 * @return
	 * @throws GitAPIException
	 */
	public static Iterable<PushResult> createRemoteBranch(Git git, String localBranch, String branchName,String username, String password) throws GitAPIException {
		if (CharSequenceUtil.isEmpty(localBranch)) {
			localBranch = Constants.MASTER;
		}
		return git
				.push()
				.setRefSpecs(new RefSpec(localBranch + ":" + Constants.R_HEADS + branchName))
				.setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password))
				.call();
	}	
	/**
	 * 删除本地分支
	 * @param git
	 * @param branchName 分支名
	 * @throws GitAPIException
	 */
	public static void deleteBranch(Git git, String branchName) throws GitAPIException {
		git.branchDelete().setBranchNames(branchName).setForce(true).call();
	}
	/**
	 * 删除远程分支
	 * @param git
	 * @param branchName
	 * @return
	 * @throws GitAPIException
	 */
	public static Iterable<PushResult> deleteRemoteBranch(Git git, String branchName,String username, String password) throws GitAPIException {
		return git.push()
        .setRemote(Constants.DEFAULT_REMOTE_NAME)
        .setRefSpecs(new RefSpec().setSource(null).setDestination(Constants.R_HEADS + branchName))
        .setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password))
        .call();
	}
}
