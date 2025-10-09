/**
 *
 */
package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.generate.annotation.ValidatorLock;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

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
	@ValidatorLock
	@GetMapping("/test-lock/{projectName}/{code}")
	public Restful<?> testLock(@PathVariable("projectName") String projectName, @PathVariable("code") String code) throws InterruptedException {
		Thread.sleep(20000L);
		return Restful.ok("");
	}

	@GetMapping("update-sa-dir")
	public Restful<?> updateSaDir(@RequestParam("projectName") String projectName) {
		return tmpService.updateSaDir(projectName);
	}

	@GetMapping("init-page-mode")
	public Restful<?> initPageMode(@RequestParam("projectName") String projectName) {
		return tmpService.initPageMode(projectName);
	}

	@GetMapping("add-all-project-permission")
	public Restful<?> addAllProjectPermission() {
		return tmpService.addAllProjectPermission();
	}

    @GetMapping("/init-page-auth")
    public Restful<?> initPageAuth(@RequestParam("projectName") String projectName) {
        return tmpService.initPageAuth(projectName);
    }

    @GetMapping("/init-project-btn-auth")
    public Restful<?> initProjectBtnAuth() {
        return tmpService.initProjectBtnAuth();
    }

    /**
     * 解决由于页面逻辑流meta属性被删除的问题
     */
    @GetMapping("/settle")
    public Restful<?> settle(@RequestParam("projectName") String projectName) {
        return tmpService.settle(projectName);
    }

    @GetMapping("/按照场景单元的所在目录名称设置其code")
    public Restful<?> setCodeBySceneUnitDirName(@RequestParam("projectName") String projectName) {
        return tmpService.setCodeBySceneUnitDirName(projectName);
    }


    @GetMapping("/init-scene-domain")
    public Restful<?> initSceneDomain(@RequestParam("projectName") String projectName) {
        return tmpService.initSceneDomain(projectName);
    }

    @Operation(summary = "修改场景单元下的资源名称为场景单元-资源名称")
    @GetMapping("/update-unit-resource-name")
    public Restful<?> updateUnitResourceName(@RequestParam("projectName") String projectName) {
        return tmpService.updateUnitResourceName(projectName);
    }


}
