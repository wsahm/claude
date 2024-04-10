/**
 *
 */
package com.sunsheen.mom.version.gogs.utils;

import java.io.File;
import java.util.Collection;
import java.util.Date;

import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RemoteRefUpdate;

import com.sunsheen.mom.version.common.pojo.Commit;
import com.sunsheen.mom.version.gogs.constants.GogsConstants;

import cn.hutool.core.date.DateUtil;

/**
 * @author zhengfan
 * @Date 2023年6月19日
 * @Type MiscUtils
 */
public class MiscUtils {
    private MiscUtils() {
        throw new IllegalArgumentException("该类不能被实例化");
    }

    /**
     * git api中相关
     */
    private static final String REPOSITORY_SUFFIX = ".git";
    private static final String SEPERATOR = "/";
    private static final String QUERY = "?";
    private static final String EQUAL = "=";

    public static final String TMP = "tmp";

    /**
     * 组装git仓库地址
     *
     * @return
     */
    public static String getGitRemoteRepositoryUrl(String... baseUrls) {
        StringBuilder sb = new StringBuilder(baseUrls[0]);
        for (int i = 1; i < baseUrls.length; i++) {
            if (sb.toString().endsWith(SEPERATOR) && baseUrls[i].startsWith(SEPERATOR)) {
                sb.deleteCharAt(sb.length() - 1);
            } else if (!sb.toString().endsWith(SEPERATOR) && !baseUrls[i].startsWith(SEPERATOR)) {
                sb.append(SEPERATOR);
            }
            sb.append(baseUrls[i]);
        }
        return sb.toString() + REPOSITORY_SUFFIX;
    }

    /**
     * 获取gogs api地址
     *
     * @param baseUrl
     * @param token
     * @param items
     * @return
     */
    public static String getGosApi(String baseUrl, String token, String... items) {
        int length = items.length;
        StringBuilder result = new StringBuilder(baseUrl);
        for (int i = 0; i < length; i++) {
            if (i == length - 1) {
                result.append(items[i]).append(QUERY);
                continue;
            }
            result.append(items[i]).append(SEPERATOR);
        }
        result.append(GogsConstants.TOKEN).append(EQUAL).append(token);
        return result.toString();
    }

    /**
     * 获取工程临时目录文件夹
     *
     * @param basePath
     * @param repository
     * @return
     */
    public static String getLocalTmpPath(String basePath, String repository) {
        return basePath + File.separator + TMP + File.separator + repository;
    }

    /**
     * 判断push是否成功
     *
     * @param pushResults
     * @return
     */
    public static boolean isPushSuccess(Iterable<PushResult> pushResults) {
        for (PushResult pushResult : pushResults) {
            Collection<RemoteRefUpdate> remoteRefUpdates = pushResult.getRemoteUpdates();
            for (RemoteRefUpdate remoteUpdate : remoteRefUpdates) {
                if (remoteUpdate.getStatus() != RemoteRefUpdate.Status.OK) {
                    return false;
                }
            }
        }

        return true;
    }
    /**
     * 将RevCommit转为Commit
     * 
     * @param revCommit
     * @return
     */
    public static Commit convertRevCommitToCommit(RevCommit revCommit) {
    	Commit commit = new Commit();
        commit.setCommitId(revCommit.getId().getName());
        commit.setMessage(revCommit.getFullMessage());
        // commitTime是秒，时间戳是毫秒
        long timestamp = revCommit.getCommitTime();
        Date date = new Date(timestamp * 1000);
        commit.setDate(DateUtil.format(date, "yyyy-MM-dd'T'HH:mm:ss"));
        
        return commit;
	}
}
