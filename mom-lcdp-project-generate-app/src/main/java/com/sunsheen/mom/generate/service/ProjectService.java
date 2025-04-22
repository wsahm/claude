package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.object.DataModelDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;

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
     * 发布页面
     * 主要是将.oml文件中记录的页面写入到前端工程的指定文件夹下
     * @param projectName
     * @return
     */
    Restful<?> publish(String projectName);

}
