package com.sunsheen.mom.generate.service;

import java.util.List;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageAddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageLimitDto;

public interface PageService {

    Restful get(String projectName, String code);

    Restful getSystem(String projectName, String code);

    Restful saveSystem(PageDto pageDto);

    Restful create(PageAddDto addDto);

    Restful save(PageDto pageDto);

    Restful delete(String projectName, String code);

    Restful rename(String projectName, String code, String name);

	/**
	 * @param projectName
	 * @param code
	 * @param type
	 * @return
	 */
	Restful findComp(String projectName, String code, String type);

    /**
     * 获取页面列表
     * @param projectName 项目名
     * @return
     */
    Restful list(String projectName);

    /**
     * 发布页面
     *
     * @param projectName
     * @param publishDtos
     * @param msg
     * @return
     */
    Restful<?> publish(String projectName, List<ProjectPublishDto> publishDtos, String msg);

    /**
     * 获取页面访问地址
     * @param projectName
     * @return
     */
    Restful web(String projectName);

	/**
	 * @param projectName
	 * @param code
	 * @return
	 */
	Restful<?> upload(PageDto pageDto);


    /**
     * 将资源库中指定的页面复制到当前工程的指定场景单元中
     * @param projectName
     * @param pageId 需要复制的页面id
     * @param parentCode 复制到那个场景单元下
     * @return
     */
    Restful<?> copyBaseSource(String projectName, String pageId, String parentCode);

    /**
     * 查询资源库中的页面
     * @param dto
     * @return
     */
    Restful<?> findBaseSource();

    /**
     * 复制页面
     * @param pageDto
     * @return
     */
    Restful copy(PageDto pageDto);

    /**
     * 删除表单字段
     *
     * @param pageDto
     * @return
     */
    Restful<?> deleteFields(PageDto pageDto);

	/**
	 * @param limitDto
	 * @return
	 */
	Restful<?> find(PageLimitDto limitDto);

    /**
     * 设置页面所属父级
     * @param projectName
     * @param code
     * @param parentCode
     * @return
     */
    Restful<?> setParent(String projectName, String code, String parentCode);
}
