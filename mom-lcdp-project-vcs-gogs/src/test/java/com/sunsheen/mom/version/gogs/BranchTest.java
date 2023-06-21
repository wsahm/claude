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
	String baseLocalPath = "D:\\\\test-workspace"+File.separator;
	String baseLocalPathTmp = "D:\\\\test-workspace"+File.separator+"tmp"+File.separator;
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
			GitUtil.mergeRemoteBranch(baseLocalPathTmp+repository, baseUrl+repository+".git",username,password,"test","refs/remotes/origin/master");
		} catch (IOException | GitAPIException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Test
	void testRollbackBranch() throws IOException, GitAPIException {
		Git git = GitUtil.getGit(baseLocalPath+repository, baseUrl+repository+".git");
		//GitUtil.rollbackLocalBranch(git, "fd0168b638b1b9b9752ff9ede76cf3975ac41322");
		GitUtil.rollbackRemoteBranch(git, "master", "fd0168b638b1b9b9752ff9ede76cf3975ac41322", username, password);
	}
}
