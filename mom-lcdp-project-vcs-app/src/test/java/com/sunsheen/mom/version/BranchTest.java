/**
 * 
 */
package com.sunsheen.mom.version;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.sunsheen.mom.version.common.service.RepositoryBranchService;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type BranchTest
 */
@SpringBootTest
class BranchTest {
	@Autowired
	private RepositoryBranchService branchService;

	@Test
	void testBranchDelete() {
		//System.out.println(branchService.delete("test3", "test111"));
		
	}
	@Test
	void testBranchCreate() {
		//System.out.println(branchService.create("devss", "test111"));
	}
	
	@Test
	void testBranchCommits() {
		
		//System.out.println(branchService.getCommitList("test111", "master"));
	}
	
	@Test
	void testMergeBranch() {
		// gogs
		//branchService.mergeRemoteBranch("test111", "master", "refs/remotes/origin/test");
		
		// svn
		branchService.mergeRemoteBranch("demo", "branches/devs", "branches/dev");
	}
	
	@Test
	void testRollbackBranch() {
		//branchService.rollBackRemoteBranch("test111", "master", "HEAD^");
		branchService.rollBackRemoteBranch("demo", "branches/devs", "29");
	}
	
	@Test
	void testConfilictSolve() {
		//branchService.conflictSolve("test111", "master");
	}
}
