package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.PageFlowDto;
import com.sunsheen.mom.generate.service.PageFlowService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "页面逻辑流管理")
@RestController
@RequestMapping("page-flow")
@CheckHealth
public class PageFlowController {

	private final PageFlowService pageFlowService;

	public PageFlowController(PageFlowService pageFlowService) {
		this.pageFlowService = pageFlowService;
	}

	@Operation(summary = "搜索页面逻辑流")
	@GetMapping("/search")
	public Restful search(@RequestParam("projectName") String projectName, @RequestParam("keyword") String keyword) {
		return pageFlowService.search(projectName, keyword);
	}

	@Operation(summary = "根据页面code获取其下的逻辑流")
	@GetMapping("/find/{projectName}/{belong}")
	public Restful getByPageCode(@PathVariable("projectName") String projectName,
			@PathVariable("belong") String pageCode) {
		return pageFlowService.getByPageCode(projectName, pageCode);
	}

	@Operation(summary = "获取页面逻辑流列表")
	@GetMapping("find")
	public Restful get(@RequestParam("projectName") String projectName) {
		return pageFlowService.find(projectName);
	}

	@Operation(summary = "获取页面逻辑流内容")
	@GetMapping("get")
	public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return pageFlowService.get(projectName, code);
	}

	@ValidatorLock
	@Log(msg = "新建页面逻辑流", type = OperateLogTypeEnums.CREATE)
	@Operation(summary = "新建页面逻辑流")
	@PostMapping("create")
	public Restful create(@RequestBody AddDto addDto) {
		return pageFlowService.create(addDto);
	}

	@ValidatorLock
	@NotFilterXss
	@Log(msg = "保存页面逻辑流", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "保存页面逻辑流")
	@PostMapping("save")
	public Restful save(@RequestBody PageFlowDto pageFlowDto) {
		return pageFlowService.save(pageFlowDto);
	}

	@ValidatorLock
	@Log(msg = "删除页面逻辑流", type = OperateLogTypeEnums.DELETE)
	@Operation(summary = "删除页面逻辑流")
	@DeleteMapping("delete")
	public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return pageFlowService.delete(projectName, code);
	}

    @Log(msg = "复制页面逻辑流", type = OperateLogTypeEnums.COPY)
	@ValidatorLock
	@Operation(summary = "复制页面逻辑流")
	@PostMapping("copy")
	public Restful copy(@RequestBody PageFlowDto pageFlowDto) {
		return pageFlowService.copy(pageFlowDto);
	}

	@ValidatorLock
	@Log(msg = "页面逻辑流重命名", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "页面逻辑流重命名")
	@PostMapping("/rename")
	public Restful rename(@RequestBody PageFlowDto pageFlowDto) {
		return pageFlowService.rename(pageFlowDto.getProjectName(), pageFlowDto.getCode(), pageFlowDto.getName());
	}

    @ValidatorLock
    @Log(msg = "从资源库中下载页面逻辑流", type = OperateLogTypeEnums.DOWNLOAD_FROM_BASE)
    @Operation(summary = "从资源库中下载页面逻辑流")
    @GetMapping("/base-source/copy")
    public Restful copyBaseSource(@RequestParam("projectName") String projectName,
                                  @RequestParam("pageFlowId") String pageFlowId,
                                  @RequestParam("parentCode") String parentCode) {
        return pageFlowService.copyBaseSource(projectName, pageFlowId, parentCode);
    }

    @ValidatorLock
    @Log(msg = "上传逻辑流到资源库中", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
    @Operation(summary = "上传逻辑流到资源库中")
    @PostMapping("/base-source/upload")
    public Restful uploadBaseSource(@RequestParam("projectName") String projectName,
                                    @RequestParam("code") String code) {
        return pageFlowService.uploadBaseSource(projectName, code);
    }

    @Operation(summary = "查询资源库中全部的页面逻辑流")
    @GetMapping("/base-source/find")
    public Restful findBaseSource() {
        return pageFlowService.findBaseSource();
    }

	@Operation(summary = "获取资源库中的页面逻辑流树")
	@GetMapping("/base-source/tree")
	public Restful getBaseSourceTree() {
		return pageFlowService.getBaseSourceTree();
	}
}
