package com.sunsheen.mom.generate.controller.project;

import java.util.List;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.vcs.CommitDto;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.annotation.NotFilterXss;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.ProjectPublishDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageAddDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageDto;
import com.sunsheen.mom.generate.pojo.dto.project.PageLimitDto;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import com.sunsheen.mom.generate.service.PageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "页面管理")
@RestController
@RequestMapping("page")
@CheckHealth
public class PageController {

	private final PageService pageService;

	public PageController(PageService pageService) {
		this.pageService = pageService;
	}

	@Operation(summary = "获取页面列表")
	@GetMapping("/list")
	public Restful list(@RequestParam("projectName") String projectName) {
		return pageService.list(projectName);
	}

	@Deprecated
	@Operation(summary = "搜索页面列表")
	@GetMapping("/search")
	public Restful search(@RequestParam("projectName") String projectName, @RequestParam("keyword") String keyword) {
		PageLimitDto limitDto = new PageLimitDto();
		limitDto.setProjectName(projectName);
		limitDto.setKeyword(keyword);

		return find(limitDto);
	}

	@Deprecated
	@Operation(summary = "根据父级code查询")
	@GetMapping("/find/{projectName}/{parentCode}")
	public Restful getByParentCode(@PathVariable("projectName") String projectName,
			@PathVariable(value = "parentCode") String parentCode,
			@RequestParam(value = "type", required = false) String type) {
		return getByParentCodeAndType(projectName, parentCode, "", type);
	}

	@Deprecated
	@Operation(summary = "根据父级id、名称、类型查询页面")
	@GetMapping("/find-by-parent-and-type/{projectName}")
	public Restful getByParentCodeAndType(@PathVariable("projectName") String projectName,
			@RequestParam(value = "parentCode", required = false) String parentCode,
			@RequestParam(value = "pageName", required = false) String pageName,
			@RequestParam(value = "type", required = false) String type) {
		PageLimitDto limitDto = new PageLimitDto(projectName, parentCode, pageName, type);
		return find(limitDto);
	}

	@Operation(summary = "获取页面列表")
	@GetMapping("find")
	public Restful<?> find(PageLimitDto limitDto) {
		return pageService.find(limitDto);
	}

	@Operation(summary = "获取页面上组件类型列表")
	@GetMapping("find/{type}")
	public Restful findComp(@RequestParam("projectName") String projectName, @RequestParam("code") String code,
			@PathVariable("type") String type) {
		return pageService.findComp(projectName, code, type);
	}

	@Operation(summary = "获取页面内容")
	@GetMapping("get")
	public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return pageService.get(projectName, code);
	}

	@ValidatorLock
	@Log(msg = "新建页面", type = OperateLogTypeEnums.CREATE)
	@Operation(summary = "新建页面")
	@PostMapping("create")
	public Restful create(@RequestBody PageAddDto addDto) {
		return pageService.create(addDto);
	}

	@NotFilterXss
	@ValidatorLock
	@Log(msg = "保存页面", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "保存页面")
	@PostMapping("save")
	public Restful save(@RequestBody PageDto pageDto) {
		return pageService.save(pageDto);
	}

	@ValidatorLock
	@Log(msg = "删除页面", type = OperateLogTypeEnums.DELETE)
	@Operation(summary = "删除页面")
	@DeleteMapping("delete")
	public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
		return pageService.delete(projectName, code);
	}

	@ValidatorLock
	@Log(msg = "页面重命名", type = OperateLogTypeEnums.UPDATE)
	@Operation(summary = "页面重命名")
	@PostMapping("/rename")
	public Restful rename(@RequestBody PageDto pageDto) {
		return pageService.rename(pageDto.getProjectName(), pageDto.getCode(), pageDto.getName());
	}

	@Log(msg = "上传页面", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
	@Operation(summary = "上传页面")
	@PostMapping("/upload")
	public Restful<?> upload(@RequestBody PageDto pageDto) {
		return pageService.upload(pageDto);
	}

	@Log(msg = "页面下载", type = OperateLogTypeEnums.DOWNLOAD_FROM_BASE)
	@Operation(summary = "将资源库中指定的页面复制到当前工程的指定场景单元中")
	@PostMapping("/base-source/copy")
	public Restful<?> copyBaseSource(@RequestParam("projectName") String projectName,
			@RequestParam("pageId") String pageId, @RequestParam("parentCode") String parentCode) {
		return pageService.copyBaseSource(projectName, pageId, parentCode);
	}

	@Operation(summary = "查询资源库中的页面")
	@GetMapping("/base-source/find")
	public Restful<?> findBaseSource() {
		return pageService.findBaseSource();
	}

//    @Operation(summary = "读取system下页面")
//    @GetMapping("/system/get")
//    public Restful getSystem(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
//        return pageService.getSystem(projectName, code);
//    }
//
//    @ValidatorLock
//    @Log(msg = "保存系统页面")
//    @Operation(summary = "保存系统页面")
//    @PostMapping("/system/save")
//    public Restful saveSystem(@RequestBody PageDto pageDto) {
//        return pageService.saveSystem(pageDto);
//    }


	@NotFilterXss
	@ValidatorLock
	@Operation(summary = "页面发布")
	@PostMapping("/publish/{projectName}")
    @Log(msg = "页面发布", type = OperateLogTypeEnums.PUBLISH, resourceType = ResourceTypeEnums.PAGE, codeFieldName="pageCode")
	public Restful<?> publish(@PathVariable("projectName") String projectName,
			@RequestBody String data, @RequestParam(value = "msg", required = false) String msg) {
        List<ProjectPublishDto> publishDtos = JSON.parseArray(data, ProjectPublishDto.class);
		return pageService.publish(projectName, publishDtos, msg);
	}

	@Operation(summary = "获取页面访问地址")
	@GetMapping("/web/{projectName}")
	public Restful web(@PathVariable("projectName") String projectName) {
		return pageService.web(projectName);
	}

	@Log(msg = "删除表单字段", type = OperateLogTypeEnums.UPDATE)
	@ValidatorLock
	@Operation(summary = "删除表单字段")
	@PutMapping("/delete-field")
	public Restful<?> deleteFields(@RequestBody PageDto pageDto) {
		return pageService.deleteFields(pageDto);
	}

	@Log(msg = "复制页面", type = OperateLogTypeEnums.COPY)
	@ValidatorLock
	@Operation(summary = "复制页面")
	@PostMapping("copy")
	public Restful copy(@RequestBody PageDto pageDto) {
		return pageService.copy(pageDto);
	}


	@Operation(summary = "设置页面所属父级")
	@ValidatorLock
	@Log(msg = "设置页面所属父级", type = OperateLogTypeEnums.UPDATE)
	@PostMapping("/set-parent")
	public Restful<?> setParent(@RequestParam("projectName") String projectName,
								@RequestParam("code") String code,
								@RequestParam("parentCode") String parentCode) {
		return pageService.setParent(projectName, code, parentCode);
	}

}
