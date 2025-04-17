///**
// *
// */
//package com.sunsheen.mom.generate.controller.task;
//
//import java.util.List;
//
//import org.springframework.web.bind.annotation.DeleteMapping;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.pojo.dto.task.ProjectDto;
//import com.sunsheen.mom.generate.service.TaskService;
//
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//
///**
// * @author zhengfan
// * @date 2024年4月7日
// */
//@Tag(name = "项目集管理")
//@RestController("项目集管理")
//@RequestMapping("/task-manage/project")
//public class ProjectController {
//	private final TaskService taskService;
//
//	public ProjectController(TaskService taskService) {
//		this.taskService = taskService;
//	}
//
//	@Operation(summary = "读取项目集列表")
//	@GetMapping("/all")
//	public Restful all(@RequestParam(value = "mode", required = false) String mode) {
//		return taskService.all(mode);
//	}
//
//	/**
//	 * 
//	 * @param account
//	 * @param pageNum  当前页，前端传值从第一页开始，值为1
//	 * @param pageSize
//	 */
//	@GetMapping("/search")
//	public Restful<List<ProjectDto>> search(@RequestParam(value = "account", required = false) String account,
//			@RequestParam(value = "pageNum", required = false) Integer pageNum,
//			@RequestParam(value = "pageSize", required = false) Integer pageSize) {
//		return taskService.search(account, pageNum, pageSize);
//	}
//
//	@GetMapping("/code")
//	public Restful code(@RequestParam("code") String code) {
//		return taskService.getDataByCode(code);
//	}
//
//	@GetMapping("/children/{code}")
//	public Restful chidrenCode(@PathVariable("code") String code) {
//		return taskService.getChildrenCodeList(code);
//	}
//
//	@GetMapping("/exist")
//	public Restful<Boolean> exist(@RequestParam("code") String code) {
//		return taskService.exist(code);
//	}
//
//	@PostMapping("/add")
//	public Restful add(@RequestBody ProjectDto project) {
//		return taskService.add(project);
//	}
//
//	@PutMapping("/update")
//	public Restful update(@RequestBody ProjectDto project) {
//		return taskService.update(project);
//	}
//
//	@DeleteMapping("/del/{code}")
//	public Restful del(@PathVariable("code") String code,
//			@RequestParam(value = "recurse", required = false) Boolean recurse) {
//		return taskService.del(code, recurse);
//	}
//}
