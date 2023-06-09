package com.sunsheen.mom.version.common.service;

import com.sunsheen.mom.common.pojo.Restful;

/**
 * 代码接口实现类
 */
public interface RepositoryCodeService {
    /**
     * 拉取操作
     *
     * @return
     */
    Object pull();

    /**
     * 同步代码到本地
     *
     * @param repository 仓库名称
     * @return
     */
    Restful pull(String repository);

    /**
     * 拉取
     *
     * @param account       用户名
     * @param password      密码
     * @param repositoryUrl 仓库地址
     * @return
     */
    Object pull(String account, String password, String repositoryUrl);

    /**
     * 推送操作
     *
     * @return
     */
    Object push();

    /**
     * 推送
     *
     * @param account       用户名
     * @param password      密码
     * @param repositoryUrl 仓库地址
     * @return
     */
    Object push(String account, String password, String repositoryUrl);

    /**
     * 提交操作
     *
     * @return
     */
    Object commit();
}
