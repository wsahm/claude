package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;

/**
 * 专业管理
 * @author wensong
 */
public interface SpecializedService {
    /**
     * 新增专业
     * @param addDto
     * @return
     */
    Restful<?> create(AddDto addDto);

    /**
     * 重命名专业
     * @param projectName
     * @param code
     * @param name
     * @return
     */
    Restful rename(String projectName, String code, String name);
}
