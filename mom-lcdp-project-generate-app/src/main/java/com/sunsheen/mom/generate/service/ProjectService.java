package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectListDto;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectService
 */
public interface ProjectService {


    /**
     * 读取历史工程列表
     *
     * @return
     */
    Restful list(ProjectListDto projectListDto);

    /**
     * 创建工程
     *
     * @param projectCreateDto
     * @return
     */
    Restful create(ProjectCreateDto projectCreateDto);

    /**
     * 工程文件操作
     *
     * @param projectOperateDto
     * @return
     */
    Restful operate(ProjectOperateDto projectOperateDto);

    /**
     * react文件列表
     *
     * @param projectName
     * @param projectType
     * @return
     */
    Restful reactFileList(String projectName, String projectType);

    /**
     * 读取文件
     *
     * @param projectName
     * @param fullName
     * @return
     */
    Restful readFile(String projectName, String fullName);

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

    /**
     * 删除操作
     * @param projectName
     * @return
     */
    Restful delete(String projectName);
}
