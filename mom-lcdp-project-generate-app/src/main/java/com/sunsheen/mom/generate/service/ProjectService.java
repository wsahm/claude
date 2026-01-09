package com.sunsheen.mom.generate.service;

import java.io.File;
import java.io.IOException;
import java.util.List;

import com.sunsheen.mom.common.pojo.dto.QueryRefInfoDto;
import com.sunsheen.mom.common.pojo.dto.QueryRefParams;
import com.sunsheen.mom.common.pojo.dto.RefInfoDto;
import com.sunsheen.mom.common.pojo.vo.QueryRefInfoVo;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.copy.CopyProjectDto;
import com.sunsheen.mom.generate.pojo.vo.ProjectResourceCountVo;
import com.sunsheen.mom.generate.pojo.vo.ReqHierachyVo;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfig;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfigCommon;
import com.sunsheen.mom.generate.pojo.dto.project.PublishDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.web.WebConfigDto;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ManageNodeVo;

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
     * 编译oml
     *
     * @param projectName
     * @return
     */
    Restful build(String projectName, String type);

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
    Restful<?> saveDbConfigCommon(String projectName, List<DbConfigCommon> configList);

    /**
     * 项目数据库连接信息上传 V2
     * @param projectName
     * @param configList
     * @return
     */
    Restful<?> saveDbConfig(String projectName, List<DbConfig> configList);

    /**
     * 获取工程发布状态
     * @param projectName
     * @return
     */
    Restful<?> getProjectPublishStatus(String projectName);

    /**
     * 项目发布状态流
     * @param projectName
     * @return
     */
    SseEmitter getProjectPublishStatusStream(String projectName) throws InterruptedException;

    /**
     * 获取可部署的节点
     * @return
     */
    Restful<List<ManageNodeVo>> getDeployableNodes();

    /**
     * 初始化项目工厂结构
     * @param projectName
     * @param mrcSceneId
     * @return
     */
    Restful<?> initFactoryStructure(String projectName, String mrcSceneId);

	/**
	 * @param publishDto
	 * @return
	 */
	Restful<?> publish(PublishDto publishDto);

    /**
     * 获取Jenkins构建日志
     *
     * @param projectName
     * @param type
     * @return
     */
    SseEmitter getJobConsoleText(String projectName, Integer type);

    /**
     * 根据项目名获取项目信息
     * @param projectNames
     * @return
     */
    Restful findProjectByNames(List<String> projectNames);

    /**
     * 获取项目中引用了基础库构件的物质的树形信息
     * @param queryRefInfoDtos
     * @return
     */
    Restful<List<QueryRefInfoVo>> getMaterialTree(List<QueryRefInfoDto> queryRefInfoDtos);

	/**
	 * @param projectName
	 * @return
	 */
    Restful<ReqHierachyVo> findReqHierarchy(String projectName);

    /**
     * 获取项目的权限
     * @param projectName
     * @return
     */
    Restful<List<PermissionsDto>> getProjectPermissions(String projectName);


    /**
     * 获取项目资源分类的数量
     * @param projectName
     * @return
     */
    Restful<List<ProjectResourceCountVo>> getProjectResourceCount(String projectName);

    /**
     * 获取所有工程
     * @return
     */
    Restful all();

    /**
     * 根据工程id拿工程信息
     * @param projectId
     * @return
     */
    Restful<?> getProjectById(String projectId);

    /**
     * 获取设计平台的项目信息创建项目
     *
     * @param taskId    任务协同平台的创建项目任务id
     * @param projectId
     * @return
     */
    Restful<?> createFromDevise(String taskId, String projectId);

    /**
     * 复制项目
     * @param copyProjectDto
     * @return
     */
    Restful<?> copyProject(CopyProjectDto copyProjectDto);

    /**
     * 导出项目模型
     * @param projectName
     * @return
     */
    Restful<File> exportProjectModel(String projectName);

    /**
     * 导出项目场景的使用说明
     * @param projectName
     * @return
     */
    Restful<File> exportProjectSceneUsage(String projectName);

    /**
     * 导出项目场景单元使用说明
     * @param projectName
     * @return
     */
    Restful<File> exportProjectSceneUnitUsage(String projectName);

    /**
     * 批量导出项目场景使用说明
     * @param projects
     * @return
     */
    Restful<File> batchExportProjectScenesUsage(List<String> projects);

    /**
     * 批量导出场景单元使用说明
     * @param projects
     * @param file
     * @return
     */
    Restful<File> batchExportProjectSceneUnitsUsage(List<String> projects, MultipartFile file) throws IOException;

    Restful<List<RefInfoDto>> getCodeInfo(List<QueryRefParams> params);
}
