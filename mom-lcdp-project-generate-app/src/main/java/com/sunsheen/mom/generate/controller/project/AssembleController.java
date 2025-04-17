//package com.sunsheen.mom.generate.controller.project;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import com.sunsheen.mom.generate.pojo.dto.assemble.AssembleDto;
//import com.sunsheen.mom.generate.service.AssembleService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@Tag(name = "服务装配")
//@RestController
//@RequestMapping("/assemble")
//@CheckHealth
//public class AssembleController {
//
//	private final AssembleService assembleService;
//
//	public AssembleController(AssembleService assembleService) {
//		this.assembleService = assembleService;
//	}
//
//	@Operation(summary = "文件名映射生成")
//	@PostMapping("/add")
//	public Restful<?> add(@RequestParam("projectName") String projectName, @RequestParam("name") String name) {
//		return assembleService.add(projectName, name);
//	}
//
//	@Operation(summary = "资源上传")
//	@PostMapping("upload")
//	public Restful<?> upload(AssembleDto assembleDto) {
//		return assembleService.upload(assembleDto);
//	}
//
//	@Operation(summary = "获取服务装配列表")
//	@GetMapping("/list")
//	public Restful<List<String>> listFileName(@RequestParam("projectName") String projectName) {
//		return assembleService.listFileName(projectName);
//	}
//
//	@Operation(summary = "获取服务装配内容")
//	@GetMapping("/find")
//	public Restful<String> find(@RequestParam("projectName") String projectName, @RequestParam("fileName") String fileName) {
//		return assembleService.find(projectName, fileName);
//	}
//
//	@Operation(summary = "删除文件")
//	@DeleteMapping("/delete")
//	public Restful<?> delete(@RequestParam("projectName") String projectName, @RequestParam("fileName") String fileName) {
//		return assembleService.delete(projectName, fileName);
//	}
//	@Operation(summary = "将选中的服务装配保存到基础资源库中")
//	@GetMapping("/save-to-base-source")
//	public Restful<?> saveToBaseSource(@RequestParam("name") String filename, @RequestParam("code") String code,@RequestParam("projectName") String projectName) {
//		return assembleService.saveToBaseSource(filename, code,projectName);
//	}
//}
