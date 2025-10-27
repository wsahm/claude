package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.PageFlowDto;

public interface PageFlowService {

    Restful get(String projectName, String code);

    Restful create(AddDto addDto);

    Restful save(PageFlowDto pageFlowDto);

    Restful delete(String projectName, String code);
    /**
     * 根据父级code删除
     * @param projectName
     * @param parentCode
     * @return
     */
    Restful<?> deleteByParentCode(String projectName, String parentCode);

    Restful copy(PageFlowDto pageFlowDto);

    Restful rename(String projectName, String code, String name);

	/**
	 * @param projectName
	 * @return
	 */
	Restful find(String projectName);

    /**
     * 根据页面code查询页面逻辑流
     * @param projectName
     * @param pageCode
     * @return
     */
    Restful getByPageCode(String projectName, String pageCode);

    /**
     * 搜索页面逻辑流
     * @param projectName
     * @param keyword
     * @return
     */
    Restful search(String projectName, String keyword);

    /**
     * 从资源库中下载页面逻辑流
     * @param projectName
     * @param pageFlowId
     * @param parentCode
     * @return
     */
    Restful copyBaseSource(String projectName, String pageFlowId, String parentCode);

    /**
     * 上传逻辑流到资源库中
     *
     * @param projectName
     * @param code
     * @return
     */
    Restful uploadBaseSource(String projectName, String code);

    /**
     * 查询资源库中全部的页面逻辑流
     * @return
     */
    Restful findBaseSource();

    /**
     * 获取资源库中的页面逻辑流树
     * @return
     */
    Restful getBaseSourceTree();
}
