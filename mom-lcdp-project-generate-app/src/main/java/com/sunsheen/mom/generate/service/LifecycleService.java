package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;

public interface LifecycleService {

    /**
     * 编译
     *
     * @param projectName
     * @param projectType
     * @return
     */
    Restful build(String projectName, String projectType);

    /**
     * 打包
     *
     * @param projectName
     * @param projectType
     * @return
     */
    Restful mvnPackage(String projectName, String projectType);

    /**
     * @param projectName
     * @return
     */
    Restful packageDown(String projectName);

    /**
     * clear操作
     *
     * @param projectName
     * @param projectType
     * @return
     */
    Restful clear(String projectName, String projectType);
}
