/**
 *
 */
package com.sunsheen.mom.generate.controller.project;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.service.TmpService;

import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @author zhengfan
 * @date 2025年5月28日
 */
@Tag(name = "一些测试接口，及兼容历史数据的处理接口")
@RestController
@RequestMapping("tmp")
public class TmpController {
	private final TmpService tmpService;

	public TmpController(TmpService tmpService) {
		this.tmpService = tmpService;
	}

	@GetMapping("/init-scene")
	public Restful<?> initScene(@RequestParam("projectName") String projectName) {
		return tmpService.changeScene(projectName);
	}
	
	@GetMapping("/init-scene-unit")
	public Restful<?> initSceneUnit(@RequestParam("projectName") String projectName) {
		return tmpService.changeSceneUnit(projectName);
	}

	@GetMapping("copy-iam")
	public Restful<?> copyIamData(@RequestParam("type") String type, @RequestParam("oldIamUrl") String oldIamUrl,
			@RequestParam("newIamUrl") String newIamUrl) {
		return tmpService.copyIamData(type, oldIamUrl, newIamUrl);
	}

	@GetMapping("update-data")
	public Restful<?> updateData(@RequestParam("projectName") String projectName) {
		return tmpService.updateData(projectName);
	}
}
