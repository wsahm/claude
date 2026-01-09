package com.sunsheen.mom.generate.controller.project;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.sunsheen.mom.common.pojo.dto.QueryRefParams;
import com.sunsheen.mom.common.pojo.dto.RefInfoDto;
import com.sunsheen.mom.generate.pojo.dto.project.copy.CopyProjectDto;
import com.sunsheen.mom.generate.pojo.dto.vcs.VcsUrlDto;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.pojo.vo.ProjectResourceCountVo;
import com.sunsheen.mom.system.pojo.PermissionsDto;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.QueryRefInfoDto;
import com.sunsheen.mom.common.pojo.vo.QueryRefInfoVo;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.CheckProjectExist;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.PageProjectDto;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfig;
import com.sunsheen.mom.generate.pojo.dto.project.DbConfigCommon;
import com.sunsheen.mom.generate.pojo.dto.project.PublishDto;
import com.sunsheen.mom.generate.pojo.dto.project.create.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.enums.log.LogAopEnums;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseProjectMetadata;
import com.sunsheen.mom.generate.pojo.vo.ManageNodeVo;
import com.sunsheen.mom.generate.service.ProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectController
 */
@Tag(name = "项目管理")
@RestController
@RequestMapping("project")
@CheckHealth
public class ProjectController {

	private final ProjectService projectService;

	public ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}

	@Operation(summary = "读取工程列表")
	@GetMapping("list")
	public Restful list(PageProjectDto pageProjectDto) {
		return projectService.list(pageProjectDto);
	}

    @Operation(summary = "查询全部工程")
    @GetMapping("all")
    public Restful all() {
        return projectService.all();
    }

	@GetMapping("find/{projectName}")
	public Restful findProjectByCode(@PathVariable("projectName") String projectName) {
		return projectService.findProjectByCode(projectName);
	}

	@Operation(summary = "根据项目名获取项目信息")
	@GetMapping("/find-by-names")
	public Restful findProjectByNames(@RequestParam("projectNames") List<String> projectNames) {
		return projectService.findProjectByNames(projectNames);
	}

//    @CheckProjectExist(validated = false)
//    @Operation(summary = "查看历史工程(版本管理仓库和服务器仓库)")
//    @GetMapping("history")
//    public Restful history() {
//        return projectService.history();
//    }

	@ValidatorLock
	@Log(msg = "创建项目", type = OperateLogTypeEnums.CREATE)
	@CheckProjectExist(validated = false)
	@Operation(summary = "创建项目")
	@PostMapping("create")
	public Restful create(@RequestBody ProjectCreateDto projectCreateDto) {
		return projectService.create(projectCreateDto);
	}

    @Log(msg = "修改项目", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "修改项目")
    @PutMapping("update")
    public Restful update(@RequestBody BaseProjectMetadata baseProjectMetadata) {
        return projectService.update(baseProjectMetadata);
    }

	@ValidatorLock
	@Log(msg = "删除项目")
	@Operation(summary = "删除项目")
	@DeleteMapping("delete/{projectName}")
	public Restful delete(@PathVariable("projectName") String projectName) {
		return projectService.delete(projectName, "");
	}

	@Operation(summary = "查看工程")
	@GetMapping("view")
	public Restful view(@RequestParam("projectName") String projectName, @RequestParam("type") String type,
			@RequestParam(name = "nodeCode", required = false) String nodeCode) {
		return projectService.view(projectName, type, nodeCode);
	}

    @Log(msg = "构建OMl")
	@ValidatorLock
	@Operation(summary = "构建OMl")
	@PostMapping("build/{projectName}")
	public Restful build(@PathVariable("projectName") String prjectName,
			@RequestParam(value = "type", required = false) String type) {
		return projectService.build(prjectName, type);
	}

	@ValidatorLock
	@Operation(summary = "全量发布，分为前后端（front, backend,all)")
	@PostMapping("publish")
	public Restful<?> publish(@RequestBody PublishDto publishDto) {
		return projectService.publish(publishDto);
	}
	
	@GetMapping("/find-req-hierarchy")
	public Restful<?> findReqHierarchy(@RequestParam("projectName") String projectName) {
		return projectService.findReqHierarchy(projectName);
	}

//    @Operation(summary = "查看前端配置")
//    @GetMapping("web/{projectName}")
//    public Restful web(@PathVariable("projectName") String projectName) {
//        return projectService.web(projectName);
//    }
//
//    @Log(msg = "修改前端配置")
//    @Operation(summary = "修改前端配置")
//    @PostMapping("web")
//    public Restful web(@RequestBody WebConfigDto webConfigDto) {
//        return projectService.web(webConfigDto);
//    }

//    @Operation(summary = "获取前端配置中需要的一些数据")
//    @GetMapping("web/{projectName}/{mode}")
//    public Restful web(@PathVariable("projectName") String projectName, @PathVariable("mode") String mode) {
//        return projectService.web(projectName, mode);
//    }
//    
//    @Operation(summary = "扫描工程信息，注册到IAM中")
//    @PostMapping("/init")
//    public Restful<?> initNavagation(@RequestParam("projectName") String projectName) {
//    	return projectService.initNavigation(projectName);
//    }

	@ValidatorLock
	@Operation(summary = "项目数据库连接信息上传通用")
	@PostMapping("/save-db-config-common")
	public Restful<?> saveDbConfigCommon(@RequestBody List<DbConfigCommon> configList,
			@RequestParam("projectName") String projectName) {
		return projectService.saveDbConfigCommon(projectName, configList);
	}

	@ValidatorLock
	@Operation(summary = "项目数据库连接信息上传")
	@PostMapping("/save-db-config")
	public Restful<?> saveDbConfig(@RequestBody List<DbConfig> configList,
			@RequestParam("projectName") String projectName) {
		return projectService.saveDbConfig(projectName, configList);
	}

	@Operation(summary = "项目发布状态")
	@GetMapping(value = "/publish-status", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public SseEmitter projectPublishStatus(@RequestParam("projectName") String projectName) throws InterruptedException {
		return projectService.getProjectPublishStatusStream(projectName);
	}

    @Operation(summary = "获取可部署的节点")
    @GetMapping("/deployable-nodes")
    public Restful<List<ManageNodeVo>> getDeployableNodes() {
        return projectService.getDeployableNodes();
    }

	@ValidatorLock
	@Operation(summary = "初始化项目工厂结构")
	@GetMapping("/init-factory-structure")
	public Restful<?> initFactoryStructure(@RequestParam("projectName") String projectName,
			@RequestParam("mrcSceneId") String mrcSceneId) {
		return projectService.initFactoryStructure(projectName, mrcSceneId);
	}

	@Operation(summary = "获取Jenkins构建日志")
	@GetMapping("/get-job-console-text")
	public SseEmitter getJobConsoleText(@RequestParam("projectName") String projectName, @RequestParam(value = "type", required = false, defaultValue = "1") Integer type) {
		return projectService.getJobConsoleText(projectName, type);
	}

	@Operation(summary = "获取项目中引用了基础库构件的物质的树形信息")
	@PostMapping("/get-material-tree")
	public Restful<List<QueryRefInfoVo>> getMaterialTree(@RequestBody List<QueryRefInfoDto> queryRefInfoDtos) {
		return projectService.getMaterialTree(queryRefInfoDtos);
	}

    @Operation(summary = "获取项目的权限")
    @GetMapping("/get-project-permissions")
    public Restful<List<PermissionsDto>> getProjectPermissions(@RequestParam("projectName") String projectName) {
        return projectService.getProjectPermissions(projectName);
    }

    @Operation(summary = "获取项目资源分类的数量")
    @GetMapping("/get-project-resource-count")
    public Restful<List<ProjectResourceCountVo>> getProjectResourceCount(@RequestParam("projectName") String projectName) {
        return projectService.getProjectResourceCount(projectName);
    }

    @Operation(summary = "根据工程id拿工程信息")
    @GetMapping("/get-project-by-id")
    public Restful<?> getProjectById(@RequestParam("projectId") String projectId) {
        return projectService.getProjectById(projectId);
    }

    @Log(msg = "获取设计平台项目信息创建项目")
    @ValidatorLock(projectNameKey = "taskId")
    @Operation(summary = "获取设计平台的项目信息创建项目")
    @GetMapping("/create-from-devise")
    public Restful<?> createFromDevise(@RequestParam("taskId") String taskId, @RequestParam("projectId") String projectId) {
    	return projectService.createFromDevise(taskId, projectId);
    }


    @ValidatorLock(projectNameKey = "targetProjectName")
    @Operation(summary = "复制项目")
    @PostMapping("/copy-project")
    public Restful<?> copyProject(@RequestBody CopyProjectDto copyProjectDto) {
    	return projectService.copyProject(copyProjectDto);
    }

	@Operation(summary = "导出项目模型")
	@GetMapping("/export-project-model")
	public ResponseEntity exportProjectModel(@RequestParam("projectName") String projectName) {
		Restful<File> restful = projectService.exportProjectModel(projectName);
		return exportFile(restful.getData());
	}

    @Operation(summary = "导出项目场景的使用说明")
    @GetMapping("/export-project-scene-usage")
    public ResponseEntity exportProjectSceneUsage(@RequestParam("projectName") String projectName) {
        Restful<File> restful = projectService.exportProjectSceneUsage(projectName);
        return exportFile(restful.getData());
    }

    @Operation(summary = "批量导出项目场景使用说明")
    @GetMapping("/batch-export-project-scenes-usage")
    public ResponseEntity batchExportProjectScenesUsage(@RequestParam("projects") List<String> projects) {
        Restful<File> restful = projectService.batchExportProjectScenesUsage(projects);
        return exportFile(restful.getData());
    }

    @Operation(summary = "导出项目场景单元使用说明")
    @GetMapping("/export-project-scene-unit-usage")
    public ResponseEntity exportProjectSceneUnitUsage(@RequestParam("projectName") String projectName) {
        Restful<File> restful = projectService.exportProjectSceneUnitUsage(projectName);
        return exportFile(restful.getData());
    }

    @Operation(summary = "批量导出场景单元使用说明")
    @PostMapping("/batch-export-project-scene-units-usage")
    public ResponseEntity batchExportProjectSceneUnitsUsage(@RequestParam("projects") List<String> projects,
                                                            @RequestParam("file")MultipartFile file) throws IOException {
        Restful<File> restful = projectService.batchExportProjectSceneUnitsUsage(projects, file);
        return exportFile(restful.getData());
    }
    @PostMapping("/find-code-info")
    public Restful<List<RefInfoDto>> getCodeInfo(@RequestBody List<QueryRefParams> queryRefParams) {
        return projectService.getCodeInfo(queryRefParams);
    }

    private ResponseEntity exportFile(File file) {
        // 创建文件资源
        Resource resource = new FileSystemResource(file);
        String filename = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8);
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);
        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try {
            return ResponseEntity.ok().headers(headers).contentLength(resource.contentLength()).body(resource);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ResponseEntity.status(500).body(null);
    }

}
