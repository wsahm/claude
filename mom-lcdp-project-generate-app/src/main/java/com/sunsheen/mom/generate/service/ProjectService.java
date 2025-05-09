package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfig;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfigV2;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;

import java.util.List;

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
    Restful list(PageProjectDto pageProjectDto);

    /**
     * 根据工程名查询工程信息
     *
     * @param projectName
     * @return
     */
    Restful findProjectByCode(String projectName);

    /**
     * 创建工程
     *
     * @param projectCreateDto
     * @return
     */
    Restful create(ProjectCreateDto projectCreateDto);

    /**
     * 删除操作
     *
     * @param projectName
     * @return
     */
    Restful delete(String projectName, String creator);

    /**
     * 工程视图
     *
     * @param projectName
     * @param type
     * @return
     */
    Restful view(String projectName, String type, String nodeCode);

    /**
     * 修改项目
     */
    Restful update(BaseProjectMetadata baseProjectMetadata);

    /**
     * 工程出码
     *
     * @param projectName
     * @return
     */
    Restful compile(String projectName);

    /**
     * 编译oml
     *
     * @param projectName
     * @return
     */
    Restful build(String projectName);

    /**
     * 获取所有历史工程
     *
     * @return
     */
    Restful history();

    /**
     * 读取工程前端配置信息
     */
    Restful web(String projectName);

    /**
     * 配置工程前端信息
     */
    Restful web(WebConfigDto webConfigDto);

    /**
     * 获取设置工程前端信息，需要的数据
     */
    Restful web(String projectName, String mode);
    
	Restful<?> initNavigation(String projectName);

    /**
     * 项目数据库连接信息上传
     * @param projectName
     * @param configList
     * @return
     */
    Restful<?> saveDbConfig(String projectName, List<DbConfig> configList);

    /**
     * 项目数据库连接信息上传 V2
     * @param projectName
     * @param configList
     * @return
     */
    Restful<?> saveDbConfigV2(String projectName, List<DbConfigV2> configList);

}
