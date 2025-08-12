package com.sunsheen.mom.base.source.service;

import com.sunsheen.mom.base.source.pojo.dto.ProjectReferenceRecordLimitDto;
import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.ProjectReferenceRecordDto;

import java.util.List;

/**
 * 项目引用构件记录
 * @author: ws
 */
public interface ProjectReferenceRecordService {
    /**
     * 插入记录
     * @param record
     * @return
     */
    Restful<?> insert(ProjectReferenceRecordDto record);

    /**
     * 查询项目引用构件
     * @param dto
     * @return
     */
    Restful<?> find(String resourceId);

    /**
     * 删除项目引用构件
     * @param projectName
     * @param code
     * @return
     */
    Restful<?> delete(String projectName, String code);
    /**
     * 删除项目引用构件
     * @param projectName
     * @param code
     * @return
     */
    Restful<?> delete(String projectName, List<String> codes);

    /**
     * 根据资源id删除项目引用构件
     * @param resourceId
     */
    void deleteByResourceId(String resourceId);
    /**
     * 根据资源ids删除项目引用构件
     * @param resourceId
     */
    void deleteByResourceIds(List<String> resourceIds);
}
