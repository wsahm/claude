/**
 * 
 */
package com.sunsheen.mom.task.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.task.pojo.entity.ProjectInfo;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.task.pojo.dto.PortalProject;
import com.sunsheen.mom.task.service.ProjectService;
import com.sunsheen.mom.task.utils.Result;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpStatus;

/**
 * @author zhengfan
 * @Date 2023年4月14日
 * @Type ProjectController
 */
@RestController
@RequestMapping("/project")
public class ProjectController {

	private final ProjectService projectService;

	public ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}

	@PostMapping("/getByCondition")
	public Result getProjectByCondition(@RequestBody Map<String, Object> param) {
		return projectService.getProjectByCondition(param);
	}

	@PostMapping("/add")
	public Result insertProject(@RequestBody ProjectInfo projectInfo) {
		return projectService.insertProject(projectInfo);
	}

	@PutMapping("/update")
	public Result updateProject(@RequestBody ProjectInfo projectInfo) {
		return projectService.updateProject(projectInfo);
	}

	@PutMapping("/archive")
	public Result archiveProject(@RequestParam("projectId") String projectId) {
		return projectService.archiveProject(projectId);
	}

	@DeleteMapping("/delete")
	public Result deleteProjectById(@RequestParam("projectId") String projectId) {
		return projectService.deleteProjectById(projectId);
	}

//	@GetMapping("/all")
//	public Restful all(@RequestParam(value = "mode", required = false) String mode) {
//		return projectService.all(mode);
//	}
//
//	/**
//	 *
//	 * @param account
//	 * @param pageNum  当前页，前端传值从第一页开始，值为1
//	 * @param pageSize
//	 * @return
//	 */
//	@GetMapping("/search")
//	public Restful<List<PortalProject>> search(@RequestParam(value = "account", required = false) String account,
//			@RequestParam(value = "pageNum", required = false) Integer pageNum,
//			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
//		return projectService.search(account, pageNum, pageSize);
//	}
//
//	@GetMapping("/code")
//	public Restful code(@RequestParam("code") String code) {
//		return projectService.getDataByCode(code);
//	}
//
//	@GetMapping("/children/{code}")
//	public Restful chidrenCode(@PathVariable("code") String code) {
//		return projectService.getChildrenCodeList(code);
//	}
//
//	@GetMapping("/exist")
//	public Restful<Boolean> exist(@RequestParam("code") String code) {
//		return projectService.exist(code);
//	}
//
//	@PostMapping("/add")
//	public Restful add(@RequestBody PortalProject project) {
//		return projectService.add(project);
//	}
//
//	@PutMapping("/update")
//	public Restful update(@RequestBody PortalProject project) {
//		return projectService.update(project);
//	}
//
//	@DeleteMapping("/del/{code}")
//	public Restful del(@PathVariable("code") String code, @RequestParam(value = "recurse", required = false) Boolean recurse) {
//		return projectService.del(code, recurse);
//	}
//
//	/**
//	 * 获取项目配置信息，业务域数量等 目前该接口数据写死
//	 *
//	 * @param projectId
//	 * @return
//	 */
//	@GetMapping("/getProjectConfigInfo/{projectId}")
//	public Result getProjectConfigInfo(@PathVariable("projectId") String projectId) {
//		if (CharSequenceUtil.isNotEmpty(projectId)) {
//			Map<String, Object> resultMap = new HashMap<>();
//			List<Map<String, Object>> infoList = new ArrayList<>();
//			Map<String, Object> infoMap = new HashMap<>();
//			infoMap.put("title", "业务域");
//			infoMap.put("domainAll", 19);
//			infoMap.put("current", 14);
//			infoMap.put("common", 5);
//			Map<String, Object> infoMap1 = new HashMap<>();
//			infoMap1.put("title", "业务场景");
//			infoMap1.put("domainAll", 12);
//			infoMap1.put("current", 10);
//			infoMap1.put("common", 2);
//			Map<String, Object> infoMap2 = new HashMap<>();
//			infoMap2.put("title", "业务对象");
//			infoMap2.put("domainAll", 20);
//			infoMap2.put("current", 5);
//			infoMap2.put("common", 15);
//			Map<String, Object> infoMap3 = new HashMap<>();
//			infoMap3.put("title", "数据模型");
//			infoMap3.put("domainAll", 15);
//			infoMap3.put("current", 5);
//			infoMap3.put("common", 10);
//			infoList.add(infoMap);
//			infoList.add(infoMap1);
//			infoList.add(infoMap2);
//			infoList.add(infoMap3);
//			resultMap.put("info", infoList);
//
//			List<Map<String, Object>> mapList = new ArrayList<>();
//			Map<String, Object> result = new HashMap<>();
//			result.put("title", "计划域");
//			result.put("domain", 1);
//			result.put("scene", 1);
//			result.put("object", 5);
//			result.put("role", 1);
//			mapList.add(result);
//			Map<String, Object> result1 = new HashMap<>();
//			result1.put("title", "资源域");
//			result1.put("domain", 1);
//			result1.put("scene", 6);
//			result1.put("object", 6);
//			result1.put("role", 2);
//			mapList.add(result1);
//			Map<String, Object> result2 = new HashMap<>();
//			result2.put("title", "物流域");
//			result2.put("domain", 2);
//			result2.put("scene", 3);
//			result2.put("object", 3);
//			result2.put("role", 3);
//			mapList.add(result2);
//			Map<String, Object> result3 = new HashMap<>();
//			result3.put("title", "生产域");
//			result3.put("domain", 3);
//			result3.put("scene", 5);
//			result3.put("object", 2);
//			result3.put("role", 1);
//			mapList.add(result3);
//			Map<String, Object> result4 = new HashMap<>();
//			result4.put("title", "质量域");
//			result4.put("domain", 2);
//			result4.put("scene", 4);
//			result4.put("object", 4);
//			result4.put("role", 2);
//			mapList.add(result4);
//			resultMap.put("domainCount", mapList);
//			return new Result(HttpStatus.HTTP_OK, "查询成功", resultMap);
//		}
//		return new Result(HttpStatus.HTTP_NO_CONTENT, "参数不能为空", null);
//	}

}
