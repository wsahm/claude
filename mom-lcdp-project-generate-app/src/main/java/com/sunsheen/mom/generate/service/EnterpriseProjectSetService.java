package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.enterprise.EnterpriseProjectSetDto;
import com.sunsheen.mom.generate.pojo.entity.EnterpriseProjectSetEntity;

import java.util.List;

/**
 * 企业项目集服务接口
 */
public interface EnterpriseProjectSetService {

    /**
     * 创建项目集
     *
     * @param enterpriseProjectSetDto 项目集信息
     * @return 结果
     */
    Restful create(EnterpriseProjectSetDto enterpriseProjectSetDto);

    /**
     * 更新项目集
     *
     * @param enterpriseProjectSetDto 项目集信息
     * @return 结果
     */
    Restful update(EnterpriseProjectSetDto enterpriseProjectSetDto);

    /**
     * 删除项目集
     *
     * @param id 项目集ID
     * @return 结果
     */
    Restful delete(String id);

    /**
     * 查询项目集详情
     *
     * @param id 项目集ID
     * @return 项目集信息
     */
    Restful detail(String id);

    /**
     * 查询项目集列表
     *
     * @param parent 父级ID，可为空
     * @return 项目集列表
     */
    Restful list(String parent);

    /**
     * 查询所有项目集
     *
     * @return 所有项目集列表
     */
    Restful all();

    /**
     * 查询项目集树状结构
     *
     * @return 项目集树状结构
     */
    Restful tree();
}