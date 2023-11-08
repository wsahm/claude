package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectListDto;

import java.nio.file.Path;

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
    Restful save(ProjectOperateDto projectOperateDto);


    Restful save(ProjectOperateDto projectOperateDto, Path path, String projectRelativePath, String projectPath);

    /**
     * 读取指定目录下的文件列表
     *
     * @param projectName
     * @param id
     * @return
     */
    Restful<ProjectNodeDto> fileList(String projectName, String id);

    /**
     * 读取文件
     *
     * @param projectName
     * @param fullName
     * @return
     */
    Restful readFile(String projectName, String fullName);

    /**
     * 删除操作
     *
     * @param projectName
     * @return
     */
    Restful delete(String projectName);

    /**
     * 打包hpk,下载
     *
     * @param filename
     * @return
     */
    Restful<Path> zipHpk(String filename);

    /**
     * 工程视图
     *
     * @param projectName
     * @param type
     * @return
     */
    Restful view(String projectName, String type);

	/**
	 * 修改项目
	 * 
	 * @param projectCreateDto
	 * @return
	 */
	Restful update(ProjectCreateDto projectCreateDto);

	/**
	 * 工程出码
	 * 
	 * @param prjectName
	 * @return
	 */
	Restful compile(String prjectName);
}
