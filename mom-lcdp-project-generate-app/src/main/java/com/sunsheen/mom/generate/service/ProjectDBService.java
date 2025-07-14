package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.generate.pojo.dto.ProjectDBDto;

import java.util.List;

public interface ProjectDBService {
    /**
     * 项目数据库列表
     * @return
     */
    Restful<List<ProjectDBDto>> list(String projectName);

    /**
     * 获取工程选择的数据源
     * @param projectName
     * @return
     */
    Restful<ProjectDBDto> getProjectDB(String projectName);

    /**
     * 选择数据源
     *
     * @param dto
     * @param projectName
     * @return
     */
    Restful<?> chooseProjectDB(ProjectDBDto dto, String projectName);

    /**
     *
     * @param projectName
     * @return
     */
    Restful<List<PageMetadata.TableConfig>> getAllTables(String projectName);
}
