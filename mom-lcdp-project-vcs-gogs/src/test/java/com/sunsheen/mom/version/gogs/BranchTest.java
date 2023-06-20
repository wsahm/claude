package com.sunsheen.mom.version.gogs;
/**
 * 
 */

import java.io.File;
import java.io.IOException;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.CannotDeleteCurrentBranchException;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.api.errors.NotMergedException;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.junit.jupiter.api.Test;

import com.sunsheen.mom.version.gogs.utils.GitUtil;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type BranchTest
 */
class BranchTest {
	String baseUrl = "http://172.18.195.101:1030/root/";
	String baseLocalPath = "D:\\\\test-workspace\\\\test2"+File.separator;
	String baseLocalPathTmp = "D:\\\\test-workspace\\\\test2"+File.separator+"tem"+File.separator;
	String username = "root";
	String password = "root";
	String repository = "test111";
	String branchName = "dev";
	
	@Test
	void testBranchTest() throws NotMergedException, CannotDeleteCurrentBranchException, GitAPIException, IOException {
		Git git = GitUtil.getGit(baseLocalPath+repository, baseUrl+repository+".git");
		// 删除分支
		git.push()
        .setRemote("origin")
        .setRefSpecs(new RefSpec().setSource(null).setDestination("refs/heads/" + branchName))
        .setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password))
        .call();
		git.close();
	}
	
	
	
	@Test
	void testBranchMergeRemoteTest() {
		try {
			GitUtil.mergeRemoteBranch(baseLocalPathTmp+repository+File.separator+"tmp", baseUrl+repository+".git",username,password,"master","refs/remotes/origin/test");
		} catch (IOException | GitAPIException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
