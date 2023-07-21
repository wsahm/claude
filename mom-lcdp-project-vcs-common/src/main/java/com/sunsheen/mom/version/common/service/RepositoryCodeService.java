package com.sunsheen.mom.version.common.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * @author wutengda
 * 代码接口实现类
 */
public interface RepositoryCodeService {

    /**
     * 拉取
     *
     * @param account       用户名
     * @param repository 仓库名称
     * @return
     */
    Restful pull(String account, String repository);
    /**
     * 推送
     *
     * @param account       用户名
     * @param repository 仓库名称
     * @return
     */
    Restful push(String account, String repository, String commitMsg);
    /**
     * 克隆
     * 
     * @param account
     * @param repository
     * @param isForce
     * @return
     */
    Restful clone(String account, String repository, boolean isForce);
    
    /**
     * 查看冲突详情
     * 
     * @param account
     * @param repository
     * @return
     */
    Restful getConfilict(String account, String repository);

    /**
     * 提交操作
     *
     * @param account       用户名
     * @param repository 仓库名称
     * @return
     * @deprecated 根据理解（业务功能与兼容svn），提交与推送将放一起
     */
    default Restful commit(String account, String repository, String commitMsg) {return null;}
}
