/**
 * 
 */
package com.sunsheen.mom.version.gogs.utils;

import java.io.File;
import java.io.IOException;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;

/**
 * @author zhengfan
 * @Date 2023年5月30日
 * @Type GogsUtil
 */
public class GogsUtil {
	/**
	 * 获取Git
	 * @param localProjectPath 本地路径
	 * @return
	 * @throws IOException
	 * @throws GitAPIException
	 */
	public static Git getGit (String localProjectPath) throws IOException, GitAPIException {
        String separator = File.separator;
        File parentFile = FileUtil.mkdir(localProjectPath);
        File gitDir = new File(localProjectPath+separator+".git");
        //本地不存在.git目录 init.git目录
        if (!gitDir.exists()){
            Git.init().setDirectory(parentFile).call();
        }
        //打开git
        return Git.open(gitDir);   
    }
	/**
	 * 获取Git
	 * @param localPath 本地路径
	 * @param remoteUrl 远程路径
	 * @return
	 * @throws IOException
	 * @throws GitAPIException
	 */
	public static Git getGit (String localPath, String remoteUrl) throws IOException, GitAPIException {
        String separator = File.separator;
        File parentFile = FileUtil.mkdir(localPath);
        File gitDir = new File(localPath+separator+".git");
        // 本地不存在.git目录 init.git目录
        if (!gitDir.exists()){
            Git.init().setDirectory(parentFile).call();
            // 不存在才设置config信息，节省性能
            storeConfig(gitDir,remoteUrl);
        }
        
        return Git.open(gitDir);   
    }

	/**
	 * 设置git config文件信息
	 * @param gitDir git目录
	 * @param remoteUrl 远程地址
	 * @throws IOException
	 */
	private static void storeConfig(File gitDir, String remoteUrl) throws IOException {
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
        config.setString("branch", "master", "remote", "origin");
        config.setString("branch", "master", "merge", "refs/heads/master");
		config.save();
	}
	
}
