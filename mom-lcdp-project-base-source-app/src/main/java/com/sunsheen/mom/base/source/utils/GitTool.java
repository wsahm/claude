package com.sunsheen.mom.base.source.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * git常用操作封装
 */
public class GitTool {
    private Git git;
    /**
     * 本地目录地址
     **/
    private final String repositoryPath;

    public GitTool(String localProjectPath) throws IOException, GitAPIException {
        String separator = File.separator;
        File file = new File(localProjectPath);
        //本地不存在目录 新建
        if(!file.exists()){
            FileUtil.mkdir(localProjectPath);
        }
        File gitFile=new File(localProjectPath+separator+".git");
        //本地不存在.git目录 init.git目录
        if(!gitFile.exists()){
            Git.init()
                    .setDirectory(file)
                    .call();
        }
        this.git = Git.open(new File(localProjectPath+separator+".git"));
        this.repositoryPath = localProjectPath;
    }

    /**
     * 关闭git
     */
    public void closeGit(){
        this.git.close();
    }

    /**
     * clone仓库
     *
     * @param remoteRepositoryUrl 远程仓库地址
     * @param username            用户名
     * @param password            密码
     */
    public void cloneRepository(String remoteRepositoryUrl, String username, String password) throws GitAPIException, IOException {
        //首先清除.git
        FileUtil.del(this.repositoryPath + File.separator+ ".git");
        git= Git.cloneRepository().setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password))
                .setURI(remoteRepositoryUrl)
                .setDirectory(new File(this.repositoryPath))
                .call();

        Repository repository = new FileRepositoryBuilder().readEnvironment().setGitDir(new File(this.repositoryPath + File.separator + ".git")).findGitDir().build();
        StoredConfig config = repository.getConfig();
        config.setString("credential", null, "helper", "store");
        config.setString("remote", "origin", "url", remoteRepositoryUrl);
        config.setString("remote", "origin", "fetch", "+refs/heads/*:refs/remotes/origin/*");
        config.setString("branch", "master", "remote", "remote");
        config.setString("branch", "master", "merge", "refs/heads/master");
        config.setString("user", null, "name", username);
        config.setString("user", null, "user", username);
        config.setString("user", null, "password", password);
        config.setString("user", null, "email", remoteRepositoryUrl);
        config.save();
    }


    /**
     * 切换分支
     *
     * @param branchName 分支名
     */
    public void checkout(String branchName) throws GitAPIException {
        git.checkout().setName(branchName).call();
    }

    /**
     * 远程拉取
     */
    public void pull() throws GitAPIException {
        git.pull().call();
    }

    public void pull(String username, String password) throws GitAPIException {
        git.pull().setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password)).call();
    }

    /**
     * 提交所有文件
     *
     * @param msg 提交消息
     */
    public void commit(String msg) throws GitAPIException {
        git.add().addFilepattern(".").call();
        git.commit().setMessage(msg).call();
    }

    /**
     * 提交指定文件
     *
     * @param msg      消息
     * @param fileName 文件名
     * @throws GitAPIException
     */
    public void commit(String msg, String fileName) throws GitAPIException {
        if (CharSequenceUtil.isNotEmpty(fileName)) {
            git.add().addFilepattern(fileName).call();
            git.commit().setMessage(msg).call();
        }
    }

    /**
     * @param username git用户名
     * @param password git密码
     * @throws GitAPIException
     */
    public void push(String username, String password) throws GitAPIException {
        RefSpec refSpec = new RefSpec("master");
        String cloneUrl = git.getRepository().getConfig().getString("remote", "origin", "url");
        git.push().setCredentialsProvider(new UsernamePasswordCredentialsProvider(username, password)).setRemote(cloneUrl).setRefSpecs(refSpec).call();
    }

    /**
     * 创建分支
     *
     * @param branchName 分支名
     */
    public void createBranch(String branchName) throws GitAPIException {
        git.branchCreate().setName(branchName).setForce(true).call();
    }

    /**
     * 清空分支内容
     *
     * @param branchName 分支名
     */
    public void clearBranch(String branchName) throws GitAPIException {
        checkout(branchName);
        Arrays.stream(Objects.requireNonNull(new File(repositoryPath).list())).filter(x -> !x.contains(".git")).forEach(x -> {
            try {
                git.rm().addFilepattern(x).call();
            } catch (GitAPIException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 获取提交历史列表
     * @return
     * @throws GitAPIException
     */
    public List<Map<String, Object>> getCommitLog() throws GitAPIException {
        Iterable<RevCommit> logs = git.log().call();
        List<Map<String,Object>> mapList=new ArrayList<>();
        SimpleDateFormat sdf=new SimpleDateFormat ("yyyy-MM-dd HH:mm:ss");
        for (RevCommit rev : logs) {
            Map<String, Object> params=new HashMap<>(4);
            params.put("commitHashId",rev.getName());
            params.put("message",rev.getShortMessage());
            params.put ("commitTime",sdf.format (new Date (rev.getCommitTime ()*1000L)));
            params.put ("commitUser",rev.getAuthorIdent ().getName ());
            mapList.add(params);
        }
        return mapList;
    }

    /**
     * 回退代 所有码到指定commId
     * @param commitHashId 需要回滚的指定commit的hashId
     * @throws GitAPIException
     */
    public void rollbackAll(String commitHashId) throws GitAPIException {
        //回滚到指定的commitId
        if(CharSequenceUtil.isNotEmpty(commitHashId)){
            git.revert().include(ObjectId.fromString(commitHashId)).setOurCommitName("OURS").call();
        }

    }

    /**
     * 回退指定文件到指定的commit 并提交到远程仓库
     * @param filePath
     * @param commitHashId
     */
    public void  rollback(String username,String password,List<String> filePath,String commitHashId) throws GitAPIException {
        for(String path:filePath){
            Iterable<RevCommit> logs = git.log().addPath(path).call();
            for (RevCommit rev : logs) {
                if(rev.getName().equals(commitHashId)){
                    git.checkout().setStartPoint(rev).addPath(path).setName("origin/master").call();
                    commit("回退代码到"+commitHashId,path);
                    push(username,password);
                    break;
                }
            }
        }


    }

}
