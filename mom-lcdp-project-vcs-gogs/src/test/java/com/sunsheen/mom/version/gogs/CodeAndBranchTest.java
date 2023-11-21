package com.sunsheen.mom.version.gogs;
/**
 * 
 */

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.eclipse.jgit.api.DiffCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.ListBranchCommand.ListMode;
import org.eclipse.jgit.api.MergeResult;
import org.eclipse.jgit.api.PullResult;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.errors.AmbiguousObjectException;
import org.eclipse.jgit.errors.IncorrectObjectTypeException;
import org.eclipse.jgit.errors.MissingObjectException;
import org.eclipse.jgit.errors.RevisionSyntaxException;
import org.eclipse.jgit.lib.AbbreviatedObjectId;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectLoader;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.api.Status;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevTree;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.eclipse.jgit.treewalk.AbstractTreeIterator;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.eclipse.jgit.treewalk.FileTreeIterator;
import org.eclipse.jgit.treewalk.TreeWalk;
import org.eclipse.jgit.treewalk.filter.PathFilter;
import org.junit.jupiter.api.Test;

import com.sunsheen.mom.version.gogs.utils.GitUtil;

/**
 * @author zhengfan
 * @Date 2023年6月29日
 * @Type CodeAndBranchTest
 * 从拉取到冲突列表
 */
class CodeAndBranchTest {
	String baseUrl = "http://172.18.195.101:1030/root/";
	String baseLocalPath = "D:\\\\test-workspace"+File.separator;
	String baseLocalPathTmp = "D:\\\\test-workspace"+File.separator+"tmp"+File.separator;
	String username = "root";
	String password = "root";
	String repository = "test111";
	String branchName = "dev";

	@Test
	void test() throws IOException, GitAPIException {
		// "GitUtil.getGit(baseLocalPath+repository, baseUrl+repository+".git");) {"
		try (Git git = Git.open(new File(baseLocalPath+repository))) {
			//Iterable<PushResult> tt = GitUtil.push(git, "master", username, password);
			//pull(git);
			//Object stashObject = GitUtil.createStash(git);
			//Object t = GitUtil.getStashList(git);
			System.out.println("冲突状态："+GitUtil.getConflictFiles(git));
			//GitUtil.add(git);
			//GitUtil.commit(git, "sfa 以ii");
			//testGitDiff(git);
			//testWorkDiff(git);
			fileContent(git);
			//itUtil.rollBack(git, "test.txt");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	
	@Test
	void testAdd() {
		try (Git git = Git.open(new File("E:\\mom-work\\mom_project_workspace\\test1116zhengfan"))){
			// 能够是被新增
			GitUtil.add(git);
			// 能够识别删除
			git.add().addFilepattern(".").setUpdate(true).call();
			GitUtil.commit(git, "test");
			GitUtil.push(git, "wutengda", "wutengda0121....");
			
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	
	@Test
	void testPushForce() {
		try (Git git = Git.open(new File("E:\\mom-work\\mom_project_workspace\\FZZBYY20231120"))){
			// 能够是被新增
			GitUtil.add(git);
			// 能够识别删除
			git.add().addFilepattern(".").setUpdate(true).call();
			GitUtil.commit(git, "test");
			git.push().setCredentialsProvider(new UsernamePasswordCredentialsProvider("wutengda",  "wutengda0121....")).setForce(true).call();
			
//			GitUtil.push(git, "wutengda", "wutengda0121....");
			
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	
	void fileContent(Git git) throws RevisionSyntaxException, MissingObjectException, IncorrectObjectTypeException, AmbiguousObjectException, IOException {
		Repository repository = git.getRepository();
		RevWalk revWalk = new RevWalk(repository);
		RevCommit commit = revWalk.parseCommit(repository.resolve("HEAD"));
		RevTree tree = commit.getTree();
		
		try (TreeWalk treeWalk = new TreeWalk(repository)) {
		    treeWalk.addTree(tree);
		    treeWalk.setRecursive(false);
		    treeWalk.setFilter(PathFilter.create("test.txt"));

		    if (treeWalk.next()) {
		        ObjectId fileId = treeWalk.getObjectId(0);
		        ObjectLoader loader = repository.open(fileId);
		        byte[] contentBytes = loader.getBytes();
		        String content = new String(contentBytes, StandardCharsets.UTF_8);
		        System.out.println(content);
		    } else {
		        System.out.println("File not found in the commit.");
		    }
		}

	}
	
	void pull(Git git) throws GitAPIException {
		//GitUtil.add(git);
		//GitUtil.commit(git, "dfa");
		PullResult pullResult = GitUtil.pull(git);
		if (pullResult.isSuccessful()) {
			
		} else {
			// 冲突文件列表
			MergeResult mergeResult = pullResult.getMergeResult();
			Object confilict = mergeResult.getConflicts();
			System.out.println(confilict);
		}
	}
	
	void testGitDiff(Git git) throws GitAPIException, IOException {
		Repository repository = git.getRepository();
		// 全加入暂存区，下面的else成为了不可达代码,只会增加改变的
		//GitUtil.add(git);
		//List<DiffEntry> diffs = GitUtil.diff(git,true);
		List<DiffEntry> diffs = GitUtil.diffHead(git);
		for (DiffEntry diffEntry : diffs) {
			AbbreviatedObjectId objectId = diffEntry.getNewId();
			
			try (ObjectReader objectReader = repository.newObjectReader()) {
			    boolean exists = objectReader.has(objectId.toObjectId());
			    if (exists) {
			        System.out.println("The ObjectId:"+ objectId.toObjectId() +" exists in the repository.");
			        // 获取修改的具体内容
		            String diffContent = GitUtil.convertDiffEntry(git, diffEntry);
		            System.out.println("Diff Content:\n" + diffContent);
			    } else {
			    	// 工作区和其他比较才会发生不存在现象，因为此add操作需要将冲突文件列表保存，在commit时删除冲突文件列表
			    	GitUtil.add(git, diffEntry.getNewPath());
			    	// 获取修改的具体内容
		            String diffContent = GitUtil.convertDiffEntry(git, diffEntry);
		            System.out.println("Diff Content:\n" + diffContent);
		            git.rm().setCached(true).addFilepattern(diffEntry.getNewPath()).call();
			        System.out.println("The ObjectId :"+ objectId.toObjectId() +"does not exist in the repository.");
			    }
			} 
		}
		
		// 移除暂存区内容
        //git.rm().setCached(true).addFilepattern("test.txt").call();
	}
	
	void testWorkDiff(Git git) {
		try  {
			Repository repository = git.getRepository();
			FileTreeIterator worTreeIterator = new FileTreeIterator(repository);
			RevCommit head = git.log().setMaxCount(1).call().iterator().next();
			DiffCommand diffCommand = git.diff();
			diffCommand.setOldTree(getTreeIterator(repository, head));
			diffCommand.setNewTree(worTreeIterator);
			// 执行比较并获取结果
	        List<DiffEntry> diffEntries = diffCommand.call();

	        for (DiffEntry diffEntry : diffEntries) {
				AbbreviatedObjectId objectId = diffEntry.getNewId();
				
				try (ObjectReader objectReader = repository.newObjectReader()) {
				    boolean exists = objectReader.has(objectId.toObjectId());
				    if (exists) {
				        System.out.println("The ObjectId:"+ objectId.toObjectId() +" exists in the repository.");
				        // 获取修改的具体内容
			            String diffContent = GitUtil.convertDiffEntry(git, diffEntry);
			            System.out.println("Diff Content:\n" + diffContent);
				    } else {
				        System.out.println("The ObjectId :"+ objectId.toObjectId() +"does not exist in the repository.");
				    }
				} 
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	
	void testDiff(Git git) {
		try  {
			Repository repository = git.getRepository();
	        // 获取当前分支的 HEAD 对象
	        RevCommit head = git.log().setMaxCount(1).call().iterator().next();
	        // 获取的其父提交信息不全
	        //RevCommit head = repository.parseCommit(GitUtil.getLocalBranchCommit(git, "master"));
	        // 创建 DiffCommand 对象
	        DiffCommand diffCommand = git.diff();
	        // repository.parseCommit(repository.resolve("origin/master"))
	        // 设置要比较的范围，例如比较当前分支的 HEAD 与前一个提交
	        diffCommand.setOldTree(getTreeIterator(repository, head.getParent(0)));
	        diffCommand.setNewTree(getTreeIterator(repository, head));

	        // 执行比较并获取结果
	        List<DiffEntry> diffEntries = diffCommand.call();

	        // 遍历每个文件的修改信息
	        for (DiffEntry entry : diffEntries) {
	            // 获取文件路径
	            String path = entry.getNewPath();

	            // 获取修改类型
	            DiffEntry.ChangeType changeType = entry.getChangeType();

	            // 输出文件路径和修改类型
	            System.out.println("File: " + path + ", Change Type: " + changeType);

	            // 如果需要查看修改的具体内容，可以通过 DiffFormatter 进行格式化输出
	            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
	            try (DiffFormatter diffFormatter = new DiffFormatter(outputStream)) {
	                diffFormatter.setRepository(repository);
	                diffFormatter.format(entry);
	            }

	            // 获取修改的具体内容
	            String diffContent = outputStream.toString();
	            System.out.println("Diff Content:\n" + diffContent);
	        }
	   
	} catch (IOException | GitAPIException e) {
	    e.printStackTrace();
	} 
	}
	
	private AbstractTreeIterator getTreeIterator(Repository repository, RevCommit commit) throws IOException {
	    CanonicalTreeParser treeParser = new CanonicalTreeParser();
	    try (ObjectReader objectReader = repository.newObjectReader()) {
	        treeParser.reset(objectReader, commit.getTree().getId());
	    }
	    
	    return treeParser;
	}
}
