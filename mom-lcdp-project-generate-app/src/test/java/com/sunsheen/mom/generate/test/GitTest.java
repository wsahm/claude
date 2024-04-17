/**
 *
 */
package com.sunsheen.mom.generate.test;

import static org.assertj.core.api.Assertions.catchException;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.PushResult;
import org.junit.jupiter.api.Test;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.gogs.utils.GitUtil;
import com.sunsheen.mom.version.gogs.utils.MiscUtils;

/**
 * @author zhengfan
 * @date 2024年4月17日
 */
public class GitTest {
	String path = "";
	String username = "wutengda";
	String password = "wutengda0121....";
	
	@Test
	void push() {
		try (Git git = GitUtil.getGit("E:\\Users\\wu_tengda\\work\\mom_project_workspace\\test0417zf", "http://git.hearker.com/wutengda/test0417zf.git", username, password)) {
            GitUtil.add(git);
            GitUtil.addU(git);
            RevCommit revCommit = GitUtil.commit(git, "dd");
            Iterable<PushResult> pushResults = GitUtil.push(git, username, password);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

}
