package com.sunsheen.mom.version.common.service;

import java.util.List;

import org.eclipse.jgit.diff.DiffEntry;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.version.common.pojo.Commit;

/**
 * @author wutengda
 * 代码接口实现类
 */
public interface RepositoryCodeService {

    /**
     * 拉取
     *
     * @return
     */
    Restful pull(String projectPath, String repositoryName);
    
    /**
     * 提交
     * @param projectPath
     * @param repositoryName
     * @param commitMsg
     * @return
     */
    Restful<Commit> commit(String projectPath, String repositoryName, String commitMsg);

    /**
     * 提交并推送,返回推送信息
     *
     * @return
     */
    Restful<Commit> commitAndPush(String projectPath, String repositoryName, String commitMsg);
    
    default Restful<?> push(String projectPath, String repositoryName) {return null;};

    /**
     * 推送指定文件
     * @param projectPath
     * @param repositoryName
     * @param commitMsg
     * @param filePaths
     * @return
     */
    Restful<Commit> push(String projectPath, String repositoryName, String commitMsg, List<String> filePaths);

    /**
     * 当前所在分支
     * 
     * @param projectPath
     * @return
     */
    default Restful<String> getCurrentBranch(String projectPath, String repositoryName) {
    	return Restful.<String>builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }
    /**
     * 克隆
     *
     * @return
     */
    Restful clone(String rootPath, String repositoryName, boolean isForce);

    /**
     * 获取冲突文件列表
     * 
     * @param projectPath
     * @param repositoryName
     * @return
     */
    default Restful getConflictFiles(String projectPath, String repositoryName) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }
    /**
     * 获取冲突详情
     * 
     * @param projectPath
     * @param repositoryName
     * @param redisConflictList
     * @return
     */
    default Restful getConflictInfo(String projectPath, String repositoryName, List<Object> redisConflictList) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }
    /**
     * 工作区与最新提交
     * 
     * @param projectPath
     * @param repositoryName
     * @param conflictPath
     * @return
     */
    default Restful diffHead(String projectPath, String repositoryName, String conflictPath) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }
    /**
     * 冲突内容转字符串，svn不需要实现，svn直接就是字符串，不用转
     * 
     * @param projectPath
     * @param repositoryName
     * @param diffEntry
     * @return
     */
    default Restful convertDiffEntry(String projectPath, String repositoryName, DiffEntry diffEntry) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }

    /**
     * 拉取代码，如果有冲突则使用本地的覆盖远程的代码
     * @param projectBackendWork
     * @param projectName
     */
    default Restful pullEnforceConflictResolution(String projectBackendWork, String projectName) {
        return Restful.builder().code(Restful.CODE_ERROR).msg("暂未实现").build();
    }
}
