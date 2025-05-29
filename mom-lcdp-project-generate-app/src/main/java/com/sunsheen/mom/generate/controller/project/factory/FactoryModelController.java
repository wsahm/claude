//package com.sunsheen.mom.generate.controller.project.factory;
//
//import com.sunsheen.mom.common.pojo.Restful;
//import com.sunsheen.mom.generate.annotation.CheckHealth;
//import com.sunsheen.mom.generate.pojo.dto.project.FactoryModelDto;
//import com.sunsheen.mom.generate.service.FactoryModelService;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.annotation.Resource;
//import org.springframework.web.bind.annotation.*;
//
///**
// * @author wanfulin
// * @date 2024.11.28
// */
//@Tag(name = "工厂模型")
//@RestController
//@RequestMapping("/factory")
//@CheckHealth
//public class FactoryModelController {
//
//	@Resource
//	private FactoryModelService factoryModelService;
//
//	@PostMapping("/add")
//	public Restful<?> addFactoryModel(@RequestBody FactoryModelDto factoryModelDto) {
//		factoryModelService.add(factoryModelDto);
//		return Restful.ok("添加成功!");
//	}
//
//	@GetMapping("/find")
//	public Restful<String> findFactoryModel(@RequestParam("key") String key) {
//		String result = factoryModelService.find(key);
//		if (null == result) {return Restful.error("文件不存在!", null);}
//		return Restful.<String>builder().data(result).build();
//	}
//
//	@PutMapping("/update")
//	public Restful<?> updateFactoryModel(@RequestBody FactoryModelDto factoryModelDto) {
//		factoryModelService.add(factoryModelDto);
//		return Restful.ok("修改成功!");
//	}
//
//	@DeleteMapping("/delete")
//	public Restful<?> deleteFactoryModel(@RequestParam("key") String key) {
//		factoryModelService.delete(key);
//		return Restful.ok("删除成功!");
//	}
//
//}



