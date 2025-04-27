package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;

/**
 * @author wensong
 */
public interface ProjectBackendService {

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
     * 修改项目
     */
    Restful update(BaseProjectMetadata baseProjectMetadata);

}
